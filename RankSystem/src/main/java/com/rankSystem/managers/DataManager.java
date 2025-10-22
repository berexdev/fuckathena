package com.rankSystem.managers;

import com.rankSystem.RankSystemPlugin;
import com.rankSystem.models.PlayerData;
import com.rankSystem.models.Rank;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DataManager {
    private final RankSystemPlugin plugin;
    private final Map<UUID, PlayerData> playerDataCache;
    private final Map<UUID, Long> loginTimes;
    private File dataFile;
    private FileConfiguration dataConfig;
    
    public DataManager(RankSystemPlugin plugin) {
        this.plugin = plugin;
        this.playerDataCache = new HashMap<>();
        this.loginTimes = new HashMap<>();
        setupDataFile();
        loadAllData();
    }
    
    private void setupDataFile() {
        dataFile = new File(plugin.getDataFolder(), "playerdata.yml");
        if (!dataFile.exists()) {
            try {
                dataFile.getParentFile().mkdirs();
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create playerdata.yml file!");
                e.printStackTrace();
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
    }
    
    private void loadAllData() {
        if (dataConfig.getConfigurationSection("players") == null) {
            return;
        }
        
        for (String uuidString : dataConfig.getConfigurationSection("players").getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(uuidString);
                String path = "players." + uuidString;
                
                int kills = dataConfig.getInt(path + ".kills", 0);
                long playtime = dataConfig.getLong(path + ".playtime", 0);
                String rankName = dataConfig.getString(path + ".rank");
                long firstJoin = dataConfig.getLong(path + ".firstJoin", System.currentTimeMillis());
                long lastSeen = dataConfig.getLong(path + ".lastSeen", System.currentTimeMillis());
                
                Rank rank = null;
                if (rankName != null) {
                    try {
                        rank = Rank.valueOf(rankName);
                    } catch (IllegalArgumentException e) {
                        plugin.getLogger().warning("Invalid rank found for player " + uuid + ": " + rankName);
                    }
                }
                
                PlayerData data = new PlayerData(uuid, kills, playtime, rank, firstJoin, lastSeen);
                playerDataCache.put(uuid, data);
                
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid UUID found in data file: " + uuidString);
            }
        }
        
        plugin.getLogger().info("Loaded data for " + playerDataCache.size() + " players.");
    }
    
    public PlayerData getPlayerData(UUID playerId) {
        return playerDataCache.computeIfAbsent(playerId, PlayerData::new);
    }
    
    public void savePlayerData(PlayerData data) {
        String path = "players." + data.getPlayerId().toString();
        
        dataConfig.set(path + ".kills", data.getKills());
        dataConfig.set(path + ".playtime", data.getPlaytimeSeconds());
        dataConfig.set(path + ".rank", data.getCurrentRank() != null ? data.getCurrentRank().name() : null);
        dataConfig.set(path + ".firstJoin", data.getFirstJoin());
        dataConfig.set(path + ".lastSeen", data.getLastSeen());
        
        saveDataFile();
    }
    
    public void saveAllData() {
        for (PlayerData data : playerDataCache.values()) {
            String path = "players." + data.getPlayerId().toString();
            
            dataConfig.set(path + ".kills", data.getKills());
            dataConfig.set(path + ".playtime", data.getPlaytimeSeconds());
            dataConfig.set(path + ".rank", data.getCurrentRank() != null ? data.getCurrentRank().name() : null);
            dataConfig.set(path + ".firstJoin", data.getFirstJoin());
            dataConfig.set(path + ".lastSeen", data.getLastSeen());
        }
        saveDataFile();
    }
    
    private void saveDataFile() {
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save playerdata.yml file!");
            e.printStackTrace();
        }
    }
    
    public void recordLogin(UUID playerId) {
        loginTimes.put(playerId, System.currentTimeMillis());
        PlayerData data = getPlayerData(playerId);
        data.setLastSeen(System.currentTimeMillis());
    }
    
    public void recordLogout(UUID playerId) {
        Long loginTime = loginTimes.remove(playerId);
        if (loginTime != null) {
            long sessionTime = (System.currentTimeMillis() - loginTime) / 1000; // Convert to seconds
            PlayerData data = getPlayerData(playerId);
            data.addPlaytime(sessionTime);
            data.setLastSeen(System.currentTimeMillis());
            savePlayerData(data);
        }
    }
    
    public void addKill(UUID playerId) {
        PlayerData data = getPlayerData(playerId);
        data.addKill();
        savePlayerData(data);
    }
}