package dev.rutbe;

import dev.rutbe.command.RutbeCommand;
import dev.rutbe.data.PlayerData;
import dev.rutbe.data.PlayerDataStore;
import dev.rutbe.gui.RankMenu;
import dev.rutbe.listener.PlaytimeListener;
import dev.rutbe.listener.StatsListener;
import dev.rutbe.rank.RankManager;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class RutbePlugin extends JavaPlugin {

    private static RutbePlugin instance;

    private Economy economy;
    private PlayerDataStore playerDataStore;
    private RankManager rankManager;

    // Tracks join timestamps for playtime accumulation
    private final Map<UUID, Long> sessionStartByPlayer = new HashMap<>();

    public static RutbePlugin getInstance() {
        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        // Hook Vault economy if present
        setupEconomy();

        // Init data store and rank manager
        this.playerDataStore = new PlayerDataStore(this);
        this.rankManager = new RankManager(this);

        // Register listeners
        Bukkit.getPluginManager().registerEvents(new StatsListener(playerDataStore), this);
        Bukkit.getPluginManager().registerEvents(new PlaytimeListener(this, playerDataStore), this);
        Bukkit.getPluginManager().registerEvents(new RankMenu.MenuListener(this, playerDataStore, rankManager), this);

        // Register command
        getCommand("rutbe").setExecutor(new RutbeCommand(playerDataStore, rankManager));

        // Resume sessions for online players on reload
        for (Player online : Bukkit.getOnlinePlayers()) {
            sessionStartByPlayer.put(online.getUniqueId(), System.currentTimeMillis());
        }

        getLogger().info("Rutbe plugin etkin!");
    }

    @Override
    public void onDisable() {
        // Accumulate playtime for currently online players
        long now = System.currentTimeMillis();
        for (Player online : Bukkit.getOnlinePlayers()) {
            UUID uuid = online.getUniqueId();
            Long start = sessionStartByPlayer.get(uuid);
            if (start != null) {
                long delta = now - start;
                PlayerData data = playerDataStore.get(uuid);
                data.addPlaytimeMillis(delta);
            }
        }
        playerDataStore.save();
        getLogger().info("Rutbe plugin devre dışı!");
    }

    private void setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            getLogger().warning("Vault bulunamadı. Ekonomi özellikleri devre dışı.");
            return;
        }
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            getLogger().warning("Vault Economy sağlayıcısı bulunamadı.");
            return;
        }
        economy = rsp.getProvider();
        getLogger().info("Vault ekonomi entegre: " + economy.getName());
    }

    public Economy getEconomy() {
        return economy;
    }

    public PlayerDataStore getPlayerDataStore() {
        return playerDataStore;
    }

    public RankManager getRankManager() {
        return rankManager;
    }

    public Map<UUID, Long> getSessionStartByPlayer() {
        return sessionStartByPlayer;
    }
}
