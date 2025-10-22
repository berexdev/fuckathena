package me.zenox.rutbe;

import net.milkbowl.vault.economy.Economy;
import me.zenox.rutbe.data.PlayerDataStore;
import me.zenox.rutbe.commands.RutbeCommand;
import me.zenox.rutbe.gui.MenuListener;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class RutbePlugin extends JavaPlugin {

    private static RutbePlugin instance;
    private Economy economy;
    private PlayerDataStore playerDataStore;

    public static RutbePlugin getInstance() {
        return instance;
    }

    public Economy getEconomy() {
        return economy;
    }

    public PlayerDataStore getPlayerDataStore() {
        return playerDataStore;
    }

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        if (!setupEconomy()) {
            getLogger().severe("Vault bulunamadı veya ekonomi sağlayıcısı yok. Lütfen Vault ve bir ekonomi eklentisi yükleyin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // Init data store
        this.playerDataStore = new PlayerDataStore();

        // Register services
        Bukkit.getPluginManager().registerEvents(new MenuListener(), this);
        RutbeCommand cmd = new RutbeCommand();
        getCommand("rutbe").setExecutor(cmd);
        getCommand("rutbe").setTabCompleter(cmd);

        getLogger().info("Rutbe eklentisi etkinleştirildi.");
    }

    @Override
    public void onDisable() {
        getLogger().info("Rutbe eklentisi devre dışı bırakıldı.");
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        economy = rsp.getProvider();
        return economy != null;
    }
}
