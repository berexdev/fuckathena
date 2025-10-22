package com.ranksystem.data;

import com.ranksystem.RankSystemPlugin;
import com.ranksystem.models.PlayerData;
import com.ranksystem.models.Rank;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class DataManager {
    
    private final RankSystemPlugin plugin;
    private final Map<UUID, PlayerData> playerDataMap;
    private final Map<UUID, Long> loginTimes;
    private final File dataFolder;
    
    public DataManager(RankSystemPlugin plugin) {
        this.plugin = plugin;
        this.playerDataMap = new ConcurrentHashMap<>();
        this.loginTimes = new ConcurrentHashMap<>();
        this.dataFolder = new File(plugin.getDataFolder(), "playerdata");
        
        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }
    }
    
    public PlayerData getPlayerData(UUID uuid) {
        return playerDataMap.computeIfAbsent(uuid, PlayerData::new);
    }
    
    public void loadPlayerData(UUID uuid) {
        File file = new File(dataFolder, uuid.toString() + ".yml");
        if (!file.exists()) {
            return;
        }
        
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        PlayerData data = new PlayerData(uuid);
        
        data.setKills(config.getInt("kills", 0));
        data.setPlaytimeMinutes(config.getLong("playtime-minutes", 0));
        data.setFirstJoin(config.getLong("first-join", System.currentTimeMillis()));
        data.setLastJoin(config.getLong("last-join", System.currentTimeMillis()));
        
        // Load owned ranks
        List<String> rankNames = config.getStringList("owned-ranks");
        Set<Rank> ownedRanks = new HashSet<>();
        for (String rankName : rankNames) {
            try {
                ownedRanks.add(Rank.valueOf(rankName));
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid rank name: " + rankName);
            }
        }
        data.setOwnedRanks(ownedRanks);
        
        playerDataMap.put(uuid, data);
    }
    
    public void savePlayerData(UUID uuid) {
        PlayerData data = playerDataMap.get(uuid);
        if (data == null) {
            return;
        }
        
        File file = new File(dataFolder, uuid.toString() + ".yml");
        YamlConfiguration config = new YamlConfiguration();
        
        config.set("kills", data.getKills());
        config.set("playtime-minutes", data.getPlaytimeMinutes());
        config.set("first-join", data.getFirstJoin());
        config.set("last-join", data.getLastJoin());
        
        // Save owned ranks
        List<String> rankNames = new ArrayList<>();
        for (Rank rank : data.getOwnedRanks()) {
            rankNames.add(rank.name());
        }
        config.set("owned-ranks", rankNames);
        
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save player data for " + uuid);
            e.printStackTrace();
        }
    }
    
    public void loadAllData() {
        if (!dataFolder.exists()) {
            return;
        }
        
        File[] files = dataFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) {
            return;
        }
        
        for (File file : files) {
            String uuidString = file.getName().replace(".yml", "");
            try {
                UUID uuid = UUID.fromString(uuidString);
                loadPlayerData(uuid);
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid UUID in filename: " + uuidString);
            }
        }
        
        plugin.getLogger().info("Loaded data for " + playerDataMap.size() + " players");
    }
    
    public void saveAllData() {
        for (UUID uuid : playerDataMap.keySet()) {
            savePlayerData(uuid);
        }
    }
    
    public void onPlayerLogin(Player player) {
        UUID uuid = player.getUniqueId();
        loadPlayerData(uuid);
        loginTimes.put(uuid, System.currentTimeMillis());
        
        PlayerData data = getPlayerData(uuid);
        data.setLastJoin(System.currentTimeMillis());
    }
    
    public void onPlayerLogout(Player player) {
        UUID uuid = player.getUniqueId();
        
        // Calculate session playtime
        Long loginTime = loginTimes.remove(uuid);
        if (loginTime != null) {
            long sessionTime = System.currentTimeMillis() - loginTime;
            long sessionMinutes = sessionTime / (60 * 1000);
            
            PlayerData data = getPlayerData(uuid);
            data.addPlaytime(sessionMinutes);
        }
        
        savePlayerData(uuid);
    }
    
    public void updatePlaytime(Player player) {
        UUID uuid = player.getUniqueId();
        Long loginTime = loginTimes.get(uuid);
        
        if (loginTime != null) {
            long sessionTime = System.currentTimeMillis() - loginTime;
            long sessionMinutes = sessionTime / (60 * 1000);
            
            PlayerData data = getPlayerData(uuid);
            // Temporarily add session time for display purposes
            // Will be saved permanently on logout
            long totalMinutes = data.getPlaytimeMinutes() + sessionMinutes;
            // This is just for display, not saved yet
        }
    }
    
    public int getCurrentPlaytimeHours(Player player) {
        UUID uuid = player.getUniqueId();
        PlayerData data = getPlayerData(uuid);
        
        long savedMinutes = data.getPlaytimeMinutes();
        
        // Add current session time
        Long loginTime = loginTimes.get(uuid);
        if (loginTime != null) {
            long sessionTime = System.currentTimeMillis() - loginTime;
            long sessionMinutes = sessionTime / (60 * 1000);
            savedMinutes += sessionMinutes;
        }
        
        return (int) (savedMinutes / 60);
    }
}
