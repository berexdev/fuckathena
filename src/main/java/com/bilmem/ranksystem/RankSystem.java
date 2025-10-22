package com.bilmem.ranksystem;

import com.bilmem.ranksystem.commands.RankCommand;
import com.bilmem.ranksystem.listeners.PlayerListener;
import com.bilmem.ranksystem.managers.RankManager;
import com.bilmem.ranksystem.managers.PlayerDataManager;
import org.bukkit.plugin.java.JavaPlugin;

public class RankSystem extends JavaPlugin {
    
    private static RankSystem instance;
    private RankManager rankManager;
    private PlayerDataManager playerDataManager;
    
    @Override
    public void onEnable() {
        instance = this;
        
        // Konfigürasyon dosyasını yükle
        saveDefaultConfig();
        
        // Manager'ları başlat
        this.rankManager = new RankManager();
        this.playerDataManager = new PlayerDataManager(this);
        
        // Komutları kaydet
        getCommand("rutbe").setExecutor(new RankCommand(this));
        
        // Event listener'ları kaydet
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        
        getLogger().info("RankSystem plugin'i başarıyla yüklendi!");
    }
    
    @Override
    public void onDisable() {
        if (playerDataManager != null) {
            playerDataManager.saveAllPlayerData();
        }
        getLogger().info("RankSystem plugin'i kapatıldı!");
    }
    
    public static RankSystem getInstance() {
        return instance;
    }
    
    public RankManager getRankManager() {
        return rankManager;
    }
    
    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }
}