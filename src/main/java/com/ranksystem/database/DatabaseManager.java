package com.ranksystem.database;

import com.ranksystem.PlayerData;
import com.ranksystem.Rank;
import com.ranksystem.RankSystem;
import org.bukkit.Bukkit;

import java.sql.*;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class DatabaseManager {
    
    private final RankSystem plugin;
    private Connection connection;
    
    public DatabaseManager(RankSystem plugin) {
        this.plugin = plugin;
    }
    
    public void initializeDatabase() {
        try {
            Class.forName("org.sqlite.JDBC");
            String url = "jdbc:sqlite:" + plugin.getDataFolder().getAbsolutePath() + "/ranksystem.db";
            connection = DriverManager.getConnection(url);
            
            createTables();
            plugin.getLogger().info("Veritabanı başarıyla başlatıldı!");
            
        } catch (ClassNotFoundException | SQLException e) {
            plugin.getLogger().severe("Veritabanı başlatılamadı: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void createTables() throws SQLException {
        String createTableSQL = """
            CREATE TABLE IF NOT EXISTS player_data (
                uuid VARCHAR(36) PRIMARY KEY,
                player_name VARCHAR(16) NOT NULL,
                kills INTEGER DEFAULT 0,
                money INTEGER DEFAULT 0,
                playtime BIGINT DEFAULT 0,
                current_rank VARCHAR(20) DEFAULT 'DEFAULT',
                last_seen BIGINT DEFAULT 0
            )
        """;
        
        try (Statement statement = connection.createStatement()) {
            statement.execute(createTableSQL);
        }
    }
    
    public CompletableFuture<PlayerData> getPlayerData(UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "SELECT * FROM player_data WHERE uuid = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, uuid.toString());
                ResultSet resultSet = statement.executeQuery();
                
                if (resultSet.next()) {
                    return new PlayerData(
                        UUID.fromString(resultSet.getString("uuid")),
                        resultSet.getString("player_name"),
                        resultSet.getInt("kills"),
                        resultSet.getInt("money"),
                        resultSet.getLong("playtime"),
                        Rank.valueOf(resultSet.getString("current_rank")),
                        resultSet.getLong("last_seen")
                    );
                }
            } catch (SQLException e) {
                plugin.getLogger().severe("Oyuncu verisi alınamadı: " + e.getMessage());
                e.printStackTrace();
            }
            return null;
        });
    }
    
    public CompletableFuture<Void> savePlayerData(PlayerData playerData) {
        return CompletableFuture.runAsync(() -> {
            String sql = """
                INSERT OR REPLACE INTO player_data 
                (uuid, player_name, kills, money, playtime, current_rank, last_seen) 
                VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
            
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, playerData.getPlayerUUID().toString());
                statement.setString(2, playerData.getPlayerName());
                statement.setInt(3, playerData.getKills());
                statement.setInt(4, playerData.getMoney());
                statement.setLong(5, playerData.getPlaytime());
                statement.setString(6, playerData.getCurrentRank().name());
                statement.setLong(7, playerData.getLastSeen());
                
                statement.executeUpdate();
            } catch (SQLException e) {
                plugin.getLogger().severe("Oyuncu verisi kaydedilemedi: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
    
    public CompletableFuture<Void> updatePlayerRank(UUID uuid, Rank newRank) {
        return CompletableFuture.runAsync(() -> {
            String sql = "UPDATE player_data SET current_rank = ? WHERE uuid = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, newRank.name());
                statement.setString(2, uuid.toString());
                statement.executeUpdate();
            } catch (SQLException e) {
                plugin.getLogger().severe("Rütbe güncellenemedi: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
    
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Veritabanı bağlantısı kapatılamadı: " + e.getMessage());
        }
    }
}