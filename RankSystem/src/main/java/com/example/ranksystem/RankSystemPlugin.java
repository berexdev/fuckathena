package com.example.ranksystem;

import com.example.ranksystem.commands.RankCommand;
import com.example.ranksystem.listeners.GUIListener;
import com.example.ranksystem.listeners.PlayerListener;
import com.example.ranksystem.managers.DataManager;
import com.example.ranksystem.managers.EconomyManager;
import com.example.ranksystem.managers.RankManager;
import org.bukkit.plugin.java.JavaPlugin;

public class RankSystemPlugin extends JavaPlugin {
    
    private static RankSystemPlugin instance;
    private DataManager dataManager;
    private RankManager rankManager;
    private EconomyManager economyManager;
    
    @Override
    public void onEnable() {
        instance = this;
        
        // Config dosyasını oluştur
        saveDefaultConfig();
        
        // Manager'ları başlat
        this.dataManager = new DataManager(this);
        this.economyManager = new EconomyManager(this);
        this.rankManager = new RankManager(this);
        
        // Komutları kaydet
        getCommand("rütbe").setExecutor(new RankCommand(this));
        
        // Event listener'ları kaydet
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        getServer().getPluginManager().registerEvents(new GUIListener(this), this);
        
        getLogger().info("RankSystem plugin başarıyla yüklendi!");
    }
    
    @Override
    public void onDisable() {
        if (dataManager != null) {
            dataManager.saveAllData();
        }
        getLogger().info("RankSystem plugin kapatıldı!");
    }
    
    public static RankSystemPlugin getInstance() {
        return instance;
    }
    
    public DataManager getDataManager() {
        return dataManager;
    }
    
    public RankManager getRankManager() {
        return rankManager;
    }
    
    public EconomyManager getEconomyManager() {
        return economyManager;
    }
}