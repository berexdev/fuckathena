package com.rankplugin.data;

import com.rankplugin.RankPlugin;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.bukkit.entity.Player;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class DataManager {
    
    private final RankPlugin plugin;
    private HikariDataSource dataSource;
    private final Map<UUID, PlayerData> playerDataCache;
    private final Map<UUID, Long> sessionStartTimes;
    
    public DataManager(RankPlugin plugin) {
        this.plugin = plugin;
        this.playerDataCache = new ConcurrentHashMap<>();
        this.sessionStartTimes = new ConcurrentHashMap<>();
        setupDatabase();
    }
    
    private void setupDatabase() {
        HikariConfig config = new HikariConfig();
        
        String dbType = plugin.getConfig().getString("database.type", "sqlite");
        
        if (dbType.equalsIgnoreCase("mysql")) {
            String host = plugin.getConfig().getString("database.mysql.host", "localhost");
            int port = plugin.getConfig().getInt("database.mysql.port", 3306);
            String database = plugin.getConfig().getString("database.mysql.database", "ranksystem");
            String username = plugin.getConfig().getString("database.mysql.username", "root");
            String password = plugin.getConfig().getString("database.mysql.password", "");
            
            config.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/" + database);
            config.setUsername(username);
            config.setPassword(password);
        } else {
            config.setJdbcUrl("jdbc:sqlite:" + plugin.getDataFolder() + "/data.db");
        }
        
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setMaxLifetime(1800000);
        config.setConnectionTimeout(5000);
        
        dataSource = new HikariDataSource(config);
        createTables();
    }
    
    private void createTables() {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            
            String sql = "CREATE TABLE IF NOT EXISTS player_data (" +
                    "uuid VARCHAR(36) PRIMARY KEY," +
                    "player_name VARCHAR(16) NOT NULL," +
                    "current_rank VARCHAR(32) DEFAULT 'default'," +
                    "kills INT DEFAULT 0," +
                    "money DOUBLE DEFAULT 0.0," +
                    "playtime BIGINT DEFAULT 0," +
                    "last_seen BIGINT DEFAULT 0" +
                    ");";
            
            stmt.execute(sql);
            
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to create database tables: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public PlayerData getPlayerData(UUID uuid) {
        return playerDataCache.get(uuid);
    }
    
    public void loadPlayerData(Player player) {
        UUID uuid = player.getUniqueId();
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT * FROM player_data WHERE uuid = ?")) {
            
            stmt.setString(1, uuid.toString());
            ResultSet rs = stmt.executeQuery();
            
            PlayerData data;
            if (rs.next()) {
                data = new PlayerData(uuid, player.getName());
                data.setCurrentRank(rs.getString("current_rank"));
                data.setKills(rs.getInt("kills"));
                data.setMoney(rs.getDouble("money"));
                data.setPlaytime(rs.getLong("playtime"));
                data.setLastSeen(rs.getLong("last_seen"));
            } else {
                data = new PlayerData(uuid, player.getName());
                savePlayerData(data);
            }
            
            playerDataCache.put(uuid, data);
            sessionStartTimes.put(uuid, System.currentTimeMillis());
            
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to load player data for " + player.getName() + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void savePlayerData(PlayerData data) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "INSERT OR REPLACE INTO player_data " +
                     "(uuid, player_name, current_rank, kills, money, playtime, last_seen) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)")) {
            
            stmt.setString(1, data.getUuid().toString());
            stmt.setString(2, data.getPlayerName());
            stmt.setString(3, data.getCurrentRank());
            stmt.setInt(4, data.getKills());
            stmt.setDouble(5, data.getMoney());
            stmt.setLong(6, data.getPlaytime());
            stmt.setLong(7, data.getLastSeen());
            
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to save player data: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void updatePlaytime(UUID uuid) {
        PlayerData data = playerDataCache.get(uuid);
        Long startTime = sessionStartTimes.get(uuid);
        
        if (data != null && startTime != null) {
            long sessionTime = (System.currentTimeMillis() - startTime) / 1000; // Convert to seconds
            data.addPlaytime(sessionTime);
            sessionStartTimes.put(uuid, System.currentTimeMillis());
        }
    }
    
    public void saveAndRemovePlayerData(UUID uuid) {
        updatePlaytime(uuid);
        PlayerData data = playerDataCache.remove(uuid);
        sessionStartTimes.remove(uuid);
        
        if (data != null) {
            data.setLastSeen(System.currentTimeMillis());
            savePlayerData(data);
        }
    }
    
    public void saveAllPlayerData() {
        for (PlayerData data : playerDataCache.values()) {
            updatePlaytime(data.getUuid());
            savePlayerData(data);
        }
    }
    
    public void closeConnection() {
        saveAllPlayerData();
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }
}