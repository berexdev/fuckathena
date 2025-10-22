package com.rankplugin;

import com.rankplugin.commands.RankCommand;
import com.rankplugin.commands.RankAdminCommand;
import com.rankplugin.data.DataManager;
import com.rankplugin.listeners.PlayerListener;
import com.rankplugin.ranks.RankManager;
import com.rankplugin.utils.ConfigManager;
import com.rankplugin.utils.EconomyHook;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class RankPlugin extends JavaPlugin {
    
    private static RankPlugin instance;
    private ConfigManager configManager;
    private DataManager dataManager;
    private RankManager rankManager;
    private EconomyHook economyHook;
    
    @Override
    public void onEnable() {
        instance = this;
        
        // Load configuration
        saveDefaultConfig();
        configManager = new ConfigManager(this);
        
        // Initialize managers
        dataManager = new DataManager(this);
        rankManager = new RankManager(this);
        
        // Hook into economy plugin
        economyHook = new EconomyHook(this);
        
        // Register commands
        getCommand("rutbe").setExecutor(new RankCommand(this));
        getCommand("rutbeadmin").setExecutor(new RankAdminCommand(this));
        
        // Register listeners
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        
        getLogger().info("RankSystem başarıyla yüklendi!");
    }
    
    @Override
    public void onDisable() {
        if (dataManager != null) {
            dataManager.closeConnection();
        }
        getLogger().info("RankSystem kapatıldı!");
    }
    
    public static RankPlugin getInstance() {
        return instance;
    }
    
    public ConfigManager getConfigManager() {
        return configManager;
    }
    
    public DataManager getDataManager() {
        return dataManager;
    }
    
    public RankManager getRankManager() {
        return rankManager;
    }
    
    public EconomyHook getEconomyHook() {
        return economyHook;
    }
}