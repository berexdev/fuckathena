package com.example.ranksystem.data;

import com.example.ranksystem.RankSystem;
import com.example.ranksystem.Rank;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerDataManager {
    
    private final RankSystem plugin;
    private final Map<UUID, PlayerData> playerDataMap;
    private final File dataFile;
    private FileConfiguration dataConfig;
    
    public PlayerDataManager(RankSystem plugin) {
        this.plugin = plugin;
        this.playerDataMap = new HashMap<>();
        this.dataFile = new File(plugin.getDataFolder(), "playerdata.yml");
        loadData();
    }
    
    public PlayerData getPlayerData(UUID uuid) {
        return playerDataMap.get(uuid);
    }
    
    public PlayerData getPlayerData(Player player) {
        return getPlayerData(player.getUniqueId());
    }
    
    public PlayerData getOrCreatePlayerData(Player player) {
        PlayerData data = getPlayerData(player);
        if (data == null) {
            data = new PlayerData(player.getUniqueId(), player.getName());
            playerDataMap.put(player.getUniqueId(), data);
        } else {
            data.setPlayerName(player.getName());
        }
        return data;
    }
    
    public void savePlayerData(PlayerData data) {
        String path = "players." + data.getPlayerUUID().toString();
        dataConfig.set(path + ".name", data.getPlayerName());
        dataConfig.set(path + ".kills", data.getKills());
        dataConfig.set(path + ".money", data.getMoney());
        dataConfig.set(path + ".playtime", data.getPlaytime());
        dataConfig.set(path + ".rank", data.getCurrentRank().name());
        dataConfig.set(path + ".lastLogin", data.getLastLogin());
    }
    
    public void saveAllData() {
        for (PlayerData data : playerDataMap.values()) {
            savePlayerData(data);
        }
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Player data kaydedilemedi: " + e.getMessage());
        }
    }
    
    private void loadData() {
        if (!dataFile.exists()) {
            plugin.saveResource("playerdata.yml", false);
        }
        
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
        
        if (dataConfig.contains("players")) {
            for (String uuidString : dataConfig.getConfigurationSection("players").getKeys(false)) {
                try {
                    UUID uuid = UUID.fromString(uuidString);
                    String name = dataConfig.getString("players." + uuidString + ".name", "Unknown");
                    int kills = dataConfig.getInt("players." + uuidString + ".kills", 0);
                    int money = dataConfig.getInt("players." + uuidString + ".money", 0);
                    long playtime = dataConfig.getLong("players." + uuidString + ".playtime", 0);
                    String rankName = dataConfig.getString("players." + uuidString + ".rank", "NONE");
                    long lastLogin = dataConfig.getLong("players." + uuidString + ".lastLogin", System.currentTimeMillis());
                    
                    Rank rank;
                    try {
                        rank = Rank.valueOf(rankName);
                    } catch (IllegalArgumentException e) {
                        rank = Rank.NONE;
                    }
                    
                    PlayerData data = new PlayerData(uuid, name, kills, money, playtime, rank);
                    data.setLastLogin(lastLogin);
                    playerDataMap.put(uuid, data);
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("Geçersiz UUID: " + uuidString);
                }
            }
        }
    }
    
    public void onPlayerJoin(Player player) {
        PlayerData data = getOrCreatePlayerData(player);
        data.updateLastLogin();
    }
    
    public void onPlayerQuit(Player player) {
        PlayerData data = getPlayerData(player);
        if (data != null) {
            data.updatePlaytime();
            savePlayerData(data);
        }
    }
    
    public void addKill(Player player) {
        PlayerData data = getOrCreatePlayerData(player);
        data.addKills(1);
        
        // Otomatik rütbe yükseltme kontrolü
        if (data.upgradeToNextRank()) {
            player.sendMessage("§a§lTebrikler! " + data.getCurrentRank().getColoredName() + " §arütbesine yükseldiniz!");
        }
    }
    
    public void addMoney(Player player, int amount) {
        PlayerData data = getOrCreatePlayerData(player);
        data.addMoney(amount);
    }
    
    public void removeMoney(Player player, int amount) {
        PlayerData data = getOrCreatePlayerData(player);
        data.removeMoney(amount);
    }
}