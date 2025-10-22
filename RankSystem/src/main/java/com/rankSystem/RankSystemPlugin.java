package com.rankSystem;

import com.rankSystem.commands.RankCommand;
import com.rankSystem.listeners.PlayerListener;
import com.rankSystem.managers.DataManager;
import com.rankSystem.managers.RankManager;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class RankSystemPlugin extends JavaPlugin {
    
    private static RankSystemPlugin instance;
    private Economy economy;
    private DataManager dataManager;
    private RankManager rankManager;
    
    @Override
    public void onEnable() {
        instance = this;
        
        // Setup Vault economy
        if (!setupEconomy()) {
            getLogger().severe("Vault economy not found! Disabling plugin...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        
        // Initialize managers
        dataManager = new DataManager(this);
        rankManager = new RankManager(this);
        
        // Register commands
        getCommand("rütbe").setExecutor(new RankCommand(this));
        
        // Register listeners
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        
        // Save default config
        saveDefaultConfig();
        
        getLogger().info("RankSystem has been enabled!");
    }
    
    @Override
    public void onDisable() {
        if (dataManager != null) {
            dataManager.saveAllData();
        }
        getLogger().info("RankSystem has been disabled!");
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
    
    public Economy getEconomy() {
        return economy;
    }
    
    public DataManager getDataManager() {
        return dataManager;
    }
    
    public RankManager getRankManager() {
        return rankManager;
    }
}