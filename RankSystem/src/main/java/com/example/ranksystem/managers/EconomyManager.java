package com.example.ranksystem.managers;

import com.example.ranksystem.RankSystemPlugin;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

public class EconomyManager {
    private final RankSystemPlugin plugin;
    private Economy economy;
    
    public EconomyManager(RankSystemPlugin plugin) {
        this.plugin = plugin;
        setupEconomy();
    }
    
    private boolean setupEconomy() {
        if (plugin.getServer().getPluginManager().getPlugin("Vault") == null) {
            plugin.getLogger().warning("Vault plugin bulunamadı! Ekonomi sistemi çalışmayacak.");
            return false;
        }
        
        RegisteredServiceProvider<Economy> rsp = plugin.getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            plugin.getLogger().warning("Ekonomi sağlayıcısı bulunamadı!");
            return false;
        }
        
        economy = rsp.getProvider();
        return economy != null;
    }
    
    public double getBalance(Player player) {
        if (economy == null) {
            return 0.0;
        }
        return economy.getBalance(player);
    }
    
    public boolean hasEconomy() {
        return economy != null;
    }
}