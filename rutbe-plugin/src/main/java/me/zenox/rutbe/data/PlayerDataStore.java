package me.zenox.rutbe.data;

import me.zenox.rutbe.RutbePlugin;
import me.zenox.rutbe.model.Rank;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public class PlayerDataStore {

    private final File dataFile;
    private final FileConfiguration config;

    public PlayerDataStore() {
        File folder = new File(RutbePlugin.getInstance().getDataFolder(), "data");
        if (!folder.exists()) folder.mkdirs();
        this.dataFile = new File(folder, "players.yml");
        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        this.config = YamlConfiguration.loadConfiguration(dataFile);
    }

    public Rank getRank(UUID uuid) {
        String path = uuid + ".rank";
        String val = config.getString(path, Rank.SAVASCI.name());
        try {
            return Rank.valueOf(val);
        } catch (IllegalArgumentException ex) {
            return Rank.SAVASCI;
        }
    }

    public void setRank(UUID uuid, Rank rank) {
        config.set(uuid + ".rank", rank.name());
        save();
    }

    public int getKills(UUID uuid) {
        return config.getInt(uuid + ".kills", 0);
    }

    public void setKills(UUID uuid, int kills) {
        config.set(uuid + ".kills", kills);
        save();
    }

    public long getPlaySeconds(UUID uuid) {
        return config.getLong(uuid + ".playSeconds", 0L);
    }

    public void setPlaySeconds(UUID uuid, long seconds) {
        config.set(uuid + ".playSeconds", seconds);
        save();
    }

    public void addSessionPlaytime(UUID uuid, long sessionSeconds) {
        long total = getPlaySeconds(uuid) + sessionSeconds;
        setPlaySeconds(uuid, total);
    }

    public void save() {
        try {
            config.save(dataFile);
        } catch (IOException e) {
            Bukkit.getLogger().severe("Oyuncu verisi kaydedilemedi: " + e.getMessage());
        }
    }
}
