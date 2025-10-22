package com.ranksystem;

import com.ranksystem.commands.RankCommand;
import com.ranksystem.database.DatabaseManager;
import com.ranksystem.listeners.PlayerListener;
import com.ranksystem.managers.PlayerDataManager;
import org.bukkit.plugin.java.JavaPlugin;

public class RankSystem extends JavaPlugin {
    
    private static RankSystem instance;
    private DatabaseManager databaseManager;
    private PlayerDataManager playerDataManager;
    
    @Override
    public void onEnable() {
        instance = this;
        
        // Config dosyasını yükle
        saveDefaultConfig();
        
        // Veritabanı bağlantısını başlat
        databaseManager = new DatabaseManager(this);
        databaseManager.initializeDatabase();
        
        // Oyuncu veri yöneticisini başlat
        playerDataManager = new PlayerDataManager(this);
        
        // Komutları kaydet
        getCommand("rutbe").setExecutor(new RankCommand(this));
        
        // Event listener'ları kaydet
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        
        getLogger().info("RankSystem plugin başarıyla yüklendi!");
    }
    
    @Override
    public void onDisable() {
        if (databaseManager != null) {
            databaseManager.closeConnection();
        }
        getLogger().info("RankSystem plugin kapatıldı!");
    }
    
    public static RankSystem getInstance() {
        return instance;
    }
    
    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }
    
    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }
}