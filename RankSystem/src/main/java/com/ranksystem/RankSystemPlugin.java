package com.ranksystem;

import com.ranksystem.commands.RankCommand;
import com.ranksystem.data.DataManager;
import com.ranksystem.listeners.PlayerListener;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class RankSystemPlugin extends JavaPlugin {
    
    private static RankSystemPlugin instance;
    private DataManager dataManager;
    private Economy economy;
    
    @Override
    public void onEnable() {
        instance = this;
        
        // Save default config
        saveDefaultConfig();
        
        // Setup Vault economy
        if (!setupEconomy()) {
            getLogger().warning("Vault not found! Economy features will be disabled.");
        }
        
        // Initialize data manager
        dataManager = new DataManager(this);
        dataManager.loadAllData();
        
        // Register commands
        getCommand("rütbe").setExecutor(new RankCommand(this));
        
        // Register listeners
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        
        // Auto-save task
        int saveInterval = getConfig().getInt("data.save-interval", 300) * 20;
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            dataManager.saveAllData();
        }, saveInterval, saveInterval);
        
        getLogger().info("§a✔ RankSystem has been enabled!");
        getLogger().info("§e★ Modern rank system with beautiful GUI is ready!");
    }
    
    @Override
    public void onDisable() {
        if (dataManager != null) {
            dataManager.saveAllData();
        }
        getLogger().info("§c✘ RankSystem has been disabled!");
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
    
    public static RankSystemPlugin getInstance() {
        return instance;
    }
    
    public DataManager getDataManager() {
        return dataManager;
    }
    
    public Economy getEconomy() {
        return economy;
    }
    
    public String getMessage(String path) {
        String message = getConfig().getString("messages." + path, path);
        return message.replace("&", "§");
    }
}
