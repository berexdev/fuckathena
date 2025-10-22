package com.server.ranksystem.data;

import com.server.ranksystem.RankSystem;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.*;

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
    
    private void loadData() {
        if (!dataFile.exists()) {
            try {
                dataFile.getParentFile().mkdirs();
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Veri dosyası oluşturulamadı!");
                e.printStackTrace();
            }
        }
        
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
        
        ConfigurationSection playersSection = dataConfig.getConfigurationSection("players");
        if (playersSection != null) {
            for (String uuidString : playersSection.getKeys(false)) {
                UUID uuid = UUID.fromString(uuidString);
                ConfigurationSection playerSection = playersSection.getConfigurationSection(uuidString);
                
                int kills = playerSection.getInt("kills", 0);
                long playtime = playerSection.getLong("playtime", 0);
                List<String> ranksList = playerSection.getStringList("unlocked_ranks");
                Set<String> unlockedRanks = new HashSet<>(ranksList);
                
                PlayerData data = new PlayerData(uuid, kills, playtime, unlockedRanks);
                playerDataMap.put(uuid, data);
            }
        }
        
        plugin.getLogger().info(playerDataMap.size() + " oyuncu verisi yüklendi!");
    }
    
    public void saveAll() {
        for (PlayerData data : playerDataMap.values()) {
            savePlayerData(data);
        }
        
        try {
            dataConfig.save(dataFile);
            plugin.getLogger().info("Tüm oyuncu verileri kaydedildi!");
        } catch (IOException e) {
            plugin.getLogger().severe("Veri kaydedilemedi!");
            e.printStackTrace();
        }
    }
    
    private void savePlayerData(PlayerData data) {
        String path = "players." + data.getUuid().toString();
        dataConfig.set(path + ".kills", data.getKills());
        dataConfig.set(path + ".playtime", data.getPlaytime());
        dataConfig.set(path + ".unlocked_ranks", new ArrayList<>(data.getUnlockedRanks()));
    }
    
    public void savePlayer(UUID uuid) {
        PlayerData data = playerDataMap.get(uuid);
        if (data != null) {
            savePlayerData(data);
            try {
                dataConfig.save(dataFile);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    
    public PlayerData getPlayerData(UUID uuid) {
        return playerDataMap.computeIfAbsent(uuid, PlayerData::new);
    }
    
    public PlayerData getPlayerData(Player player) {
        return getPlayerData(player.getUniqueId());
    }
}
