package com.example.rutbe;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public final class RutbePlugin extends JavaPlugin {

    private static RutbePlugin instance;
    private Economy economy;
    private Permission permission;

    public static RutbePlugin getInstance() {
        return instance;
    }

    public Economy getEconomy() {
        return economy;
    }

    public Permission getPermission() {
        return permission;
    }

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        if (!setupVault()) {
            getLogger().severe("Vault bulunamadı veya ekonomi/permission sağlayıcısı yok! Plugin devre dışı bırakılıyor.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // Register managers, listeners and command
        RankManager rankManager = new RankManager(this);
        StatsManager statsManager = new StatsManager(this);
        GUIManager guiManager = new GUIManager(this, rankManager, statsManager);

        Bukkit.getPluginManager().registerEvents(statsManager, this);
        Bukkit.getPluginManager().registerEvents(guiManager, this);

        getCommand("rutbe").setExecutor(new RutbeCommand(guiManager));
        getCommand("rutbe").setTabCompleter(new RutbeCommand(guiManager));
    }

    private boolean setupVault() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> econProvider = getServer().getServicesManager().getRegistration(Economy.class);
        if (econProvider == null) {
            return false;
        }
        economy = econProvider.getProvider();

        RegisteredServiceProvider<Permission> permProvider = getServer().getServicesManager().getRegistration(Permission.class);
        if (permProvider == null) {
            return false;
        }
        permission = permProvider.getProvider();
        return true;
    }
}
