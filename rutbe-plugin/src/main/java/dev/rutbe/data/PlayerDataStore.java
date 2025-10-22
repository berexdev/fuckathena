package dev.rutbe.data;

import dev.rutbe.RutbePlugin;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerDataStore {
    private final RutbePlugin plugin;
    private final File dataFile;
    private final FileConfiguration config;

    private final Map<UUID, PlayerData> cache = new HashMap<>();

    public PlayerDataStore(RutbePlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "players.yml");
        if (!dataFile.exists()) {
            try {
                plugin.getDataFolder().mkdirs();
                dataFile.createNewFile();
            } catch (IOException e) {
                throw new RuntimeException("players.yml oluşturulamadı", e);
            }
        }
        this.config = YamlConfiguration.loadConfiguration(dataFile);
        loadAll();
    }

    private void loadAll() {
        cache.clear();
        ConfigurationSection playersSec = config.getConfigurationSection("players");
        if (playersSec == null) return;
        for (String key : playersSec.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                ConfigurationSection sec = playersSec.getConfigurationSection(key);
                PlayerData data = new PlayerData(uuid);
                data.setLastKnownName(sec.getString("name", ""));
                data.setKills(sec.getInt("kills", 0));
                data.setPlaytimeMillis(sec.getLong("playtime", 0L));
                data.setCurrentRankId(sec.getString("rank", null));
                cache.put(uuid, data);
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    public PlayerData get(UUID uuid) {
        return cache.computeIfAbsent(uuid, PlayerData::new);
    }

    public void save() {
        FileConfiguration out = new YamlConfiguration();
        for (Map.Entry<UUID, PlayerData> e : cache.entrySet()) {
            String key = e.getKey().toString();
            PlayerData d = e.getValue();
            out.set("players." + key + ".name", d.getLastKnownName());
            out.set("players." + key + ".kills", d.getKills());
            out.set("players." + key + ".playtime", d.getPlaytimeMillis());
            out.set("players." + key + ".rank", d.getCurrentRankId());
        }
        try {
            out.save(dataFile);
        } catch (IOException ex) {
            Bukkit.getLogger().severe("players.yml kaydedilemedi: " + ex.getMessage());
        }
    }
}
