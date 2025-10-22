package com.server.ranksystem;

import com.server.ranksystem.commands.RankCommand;
import com.server.ranksystem.data.PlayerDataManager;
import com.server.ranksystem.listeners.PlayerListener;
import com.server.ranksystem.rank.RankManager;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class RankSystem extends JavaPlugin {
    
    private static RankSystem instance;
    private RankManager rankManager;
    private PlayerDataManager playerDataManager;
    private Economy economy;
    
    @Override
    public void onEnable() {
        instance = this;
        
        // Config kaydet / Save config
        saveDefaultConfig();
        
        // Vault kurulumu / Setup Vault
        if (!setupEconomy()) {
            getLogger().severe("Vault bulunamadı! Plugin devre dışı bırakılıyor.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        
        // Yöneticileri başlat / Initialize managers
        this.rankManager = new RankManager(this);
        this.playerDataManager = new PlayerDataManager(this);
        
        // Komutları kaydet / Register commands
        getCommand("rütbe").setExecutor(new RankCommand(this));
        
        // Dinleyicileri kaydet / Register listeners
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        
        getLogger().info("RankSystem başarıyla yüklendi!");
    }
    
    @Override
    public void onDisable() {
        if (playerDataManager != null) {
            playerDataManager.saveAll();
        }
        getLogger().info("RankSystem kapatıldı!");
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
    
    public static RankSystem getInstance() {
        return instance;
    }
    
    public RankManager getRankManager() {
        return rankManager;
    }
    
    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }
    
    public Economy getEconomy() {
        return economy;
    }
}
