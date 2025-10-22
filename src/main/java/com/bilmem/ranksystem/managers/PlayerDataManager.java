package com.bilmem.ranksystem.managers;

import com.bilmem.ranksystem.RankSystem;
import com.bilmem.ranksystem.models.PlayerData;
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
        loadPlayerData();
    }
    
    public PlayerData getPlayerData(UUID playerId) {
        return playerDataMap.get(playerId);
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
            data.updateLastLogin();
        }
        return data;
    }
    
    public void savePlayerData(PlayerData data) {
        if (data == null) return;
        
        String path = "players." + data.getPlayerId().toString();
        dataConfig.set(path + ".name", data.getPlayerName());
        dataConfig.set(path + ".kills", data.getKills());
        dataConfig.set(path + ".money", data.getMoney());
        dataConfig.set(path + ".playtime", data.getPlaytime());
        dataConfig.set(path + ".currentRank", data.getCurrentRank());
        dataConfig.set(path + ".lastLogin", data.getLastLogin());
        
        saveConfig();
    }
    
    public void saveAllPlayerData() {
        for (PlayerData data : playerDataMap.values()) {
            savePlayerData(data);
        }
    }
    
    private void loadPlayerData() {
        if (!dataFile.exists()) {
            plugin.saveResource("playerdata.yml", false);
        }
        
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
        
        if (dataConfig.contains("players")) {
            for (String playerIdStr : dataConfig.getConfigurationSection("players").getKeys(false)) {
                try {
                    UUID playerId = UUID.fromString(playerIdStr);
                    String path = "players." + playerIdStr;
                    
                    String name = dataConfig.getString(path + ".name", "Unknown");
                    int kills = dataConfig.getInt(path + ".kills", 0);
                    int money = dataConfig.getInt(path + ".money", 0);
                    int playtime = dataConfig.getInt(path + ".playtime", 0);
                    String currentRank = dataConfig.getString(path + ".currentRank", "none");
                    long lastLogin = dataConfig.getLong(path + ".lastLogin", System.currentTimeMillis());
                    
                    PlayerData data = new PlayerData(playerId, name, kills, money, playtime, currentRank, lastLogin);
                    playerDataMap.put(playerId, data);
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("Geçersiz UUID: " + playerIdStr);
                }
            }
        }
    }
    
    private void saveConfig() {
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Player data dosyası kaydedilemedi: " + e.getMessage());
        }
    }
    
    public void removePlayerData(UUID playerId) {
        playerDataMap.remove(playerId);
        dataConfig.set("players." + playerId.toString(), null);
        saveConfig();
    }
}