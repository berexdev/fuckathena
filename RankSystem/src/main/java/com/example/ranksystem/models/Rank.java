package com.example.ranksystem.models;

import org.bukkit.Material;

public class Rank {
    private final String name;
    private final int kills;
    private final double money;
    private final long playtime;
    private final String displayName;
    private final Material material;
    
    public Rank(String name, int kills, double money, long playtime, String displayName, Material material) {
        this.name = name;
        this.kills = kills;
        this.money = money;
        this.playtime = playtime;
        this.displayName = displayName;
        this.material = material;
    }
    
    public String getName() {
        return name;
    }
    
    public int getKills() {
        return kills;
    }
    
    public double getMoney() {
        return money;
    }
    
    public long getPlaytime() {
        return playtime;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public Material getMaterial() {
        return material;
    }
    
    public boolean canUpgrade(int playerKills, double playerMoney, long playerPlaytime) {
        return playerKills >= kills && playerMoney >= money && playerPlaytime >= playtime;
    }
}