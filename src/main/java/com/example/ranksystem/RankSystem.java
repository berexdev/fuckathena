package com.example.ranksystem;

import com.example.ranksystem.commands.RankCommand;
import com.example.ranksystem.data.PlayerDataManager;
import com.example.ranksystem.listeners.PlayerListener;
import org.bukkit.plugin.java.JavaPlugin;

public class RankSystem extends JavaPlugin {
    
    private static RankSystem instance;
    private PlayerDataManager playerDataManager;
    
    @Override
    public void onEnable() {
        instance = this;
        
        // Config dosyasını yükle
        saveDefaultConfig();
        
        // PlayerDataManager'ı başlat
        playerDataManager = new PlayerDataManager(this);
        
        // Komutları kaydet
        getCommand("rutbe").setExecutor(new RankCommand(this));
        
        // Event listener'ları kaydet
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        
        getLogger().info("RankSystem plugin başarıyla yüklendi!");
    }
    
    @Override
    public void onDisable() {
        if (playerDataManager != null) {
            playerDataManager.saveAllData();
        }
        getLogger().info("RankSystem plugin kapatıldı!");
    }
    
    public static RankSystem getInstance() {
        return instance;
    }
    
    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }
}