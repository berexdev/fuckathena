package com.rankplugin.utils;

import com.rankplugin.RankPlugin;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

public class EconomyHook {
    
    private final RankPlugin plugin;
    private Object economy;
    private boolean enabled = false;
    
    public EconomyHook(RankPlugin plugin) {
        this.plugin = plugin;
        setupEconomy();
    }
    
    private void setupEconomy() {
        if (plugin.getServer().getPluginManager().getPlugin("Vault") == null) {
            plugin.getLogger().warning("Vault not found! Economy features disabled.");
            return;
        }
        
        try {
            Class<?> economyClass = Class.forName("net.milkbowl.vault.economy.Economy");
            RegisteredServiceProvider<?> rsp = plugin.getServer().getServicesManager().getRegistration(economyClass);
            
            if (rsp == null) {
                plugin.getLogger().warning("No economy plugin found! Economy features disabled.");
                return;
            }
            
            economy = rsp.getProvider();
            enabled = true;
            plugin.getLogger().info("Economy hooked successfully!");
            
        } catch (ClassNotFoundException e) {
            plugin.getLogger().warning("Vault Economy class not found! Economy features disabled.");
        }
    }
    
    public boolean isEnabled() {
        return enabled;
    }
    
    public double getBalance(Player player) {
        if (!enabled || economy == null) return 0.0;
        
        try {
            java.lang.reflect.Method getBalance = economy.getClass().getMethod("getBalance", org.bukkit.OfflinePlayer.class);
            return (double) getBalance.invoke(economy, player);
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to get player balance: " + e.getMessage());
            return 0.0;
        }
    }
    
    public boolean hasBalance(Player player, double amount) {
        return getBalance(player) >= amount;
    }
}