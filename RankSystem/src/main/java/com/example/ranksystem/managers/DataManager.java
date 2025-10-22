package com.example.ranksystem.managers;

import com.example.ranksystem.RankSystemPlugin;
import com.example.ranksystem.models.PlayerData;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DataManager {
    private final RankSystemPlugin plugin;
    private final Map<UUID, PlayerData> playerDataMap;
    private final File dataFile;
    private FileConfiguration dataConfig;
    
    public DataManager(RankSystemPlugin plugin) {
        this.plugin = plugin;
        this.playerDataMap = new HashMap<>();
        this.dataFile = new File(plugin.getDataFolder(), "playerdata.yml");
        loadData();
    }
    
    private void loadData() {
        if (!dataFile.exists()) {
            try {
                dataFile.getParentFile().mkdirs();
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Veri dosyası oluşturulamadı: " + e.getMessage());
                return;
            }
        }
        
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
        
        if (dataConfig.getConfigurationSection("players") != null) {
            for (String uuidString : dataConfig.getConfigurationSection("players").getKeys(false)) {
                try {
                    UUID uuid = UUID.fromString(uuidString);
                    String rank = dataConfig.getString("players." + uuidString + ".rank", "Yok");
                    int kills = dataConfig.getInt("players." + uuidString + ".kills", 0);
                    long playtime = dataConfig.getLong("players." + uuidString + ".playtime", 0);
                    
                    PlayerData playerData = new PlayerData(uuid, rank, kills, playtime);
                    playerDataMap.put(uuid, playerData);
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("Geçersiz UUID: " + uuidString);
                }
            }
        }
    }
    
    public void saveData() {
        for (PlayerData playerData : playerDataMap.values()) {
            String uuidString = playerData.getUuid().toString();
            dataConfig.set("players." + uuidString + ".rank", playerData.getCurrentRank());
            dataConfig.set("players." + uuidString + ".kills", playerData.getKills());
            dataConfig.set("players." + uuidString + ".playtime", playerData.getTotalPlaytime());
        }
        
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Veri dosyası kaydedilemedi: " + e.getMessage());
        }
    }
    
    public void saveAllData() {
        // Tüm oyuncuların oyun sürelerini güncelle
        for (PlayerData playerData : playerDataMap.values()) {
            playerData.updatePlaytime();
        }
        saveData();
    }
    
    public PlayerData getPlayerData(UUID uuid) {
        return playerDataMap.computeIfAbsent(uuid, PlayerData::new);
    }
    
    public void savePlayerData(UUID uuid) {
        PlayerData playerData = playerDataMap.get(uuid);
        if (playerData != null) {
            playerData.updatePlaytime();
            String uuidString = uuid.toString();
            dataConfig.set("players." + uuidString + ".rank", playerData.getCurrentRank());
            dataConfig.set("players." + uuidString + ".kills", playerData.getKills());
            dataConfig.set("players." + uuidString + ".playtime", playerData.getTotalPlaytime());
            
            try {
                dataConfig.save(dataFile);
            } catch (IOException e) {
                plugin.getLogger().severe("Oyuncu verisi kaydedilemedi: " + e.getMessage());
            }
        }
    }
}