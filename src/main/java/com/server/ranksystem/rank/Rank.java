package com.server.ranksystem.rank;

import org.bukkit.ChatColor;

public class Rank {
    
    private final String name;
    private final String displayName;
    private final int killsRequired;
    private final double moneyRequired;
    private final long playtimeRequired; // saniye cinsinden / in seconds
    private final String permission;
    private final int order;
    
    public Rank(String name, String displayName, int killsRequired, double moneyRequired, 
                long playtimeRequired, String permission, int order) {
        this.name = name;
        this.displayName = ChatColor.translateAlternateColorCodes('&', displayName);
        this.killsRequired = killsRequired;
        this.moneyRequired = moneyRequired;
        this.playtimeRequired = playtimeRequired;
        this.permission = permission;
        this.order = order;
    }
    
    public String getName() {
        return name;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public int getKillsRequired() {
        return killsRequired;
    }
    
    public double getMoneyRequired() {
        return moneyRequired;
    }
    
    public long getPlaytimeRequired() {
        return playtimeRequired;
    }
    
    public String getPermission() {
        return permission;
    }
    
    public int getOrder() {
        return order;
    }
    
    public long getPlaytimeRequiredHours() {
        return playtimeRequired / 3600;
    }
}
