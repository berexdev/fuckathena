package com.rankSystem.models;

import org.bukkit.Material;

public enum Rank {
    SAVAŞÇI("Savaşçı", 1000, 3000, 36000, Material.IRON_SWORD, "§6Savaşçı", 
            new String[]{"§7Gereksinimler:", "§c• 1,000 Öldürme", "§a• 3,000 Para", "§b• 10 Saat Oyun Süresi"}),
    
    ŞÖVALYE("Şövalye", 3000, 6000, 72000, Material.DIAMOND_SWORD, "§bŞövalye", 
            new String[]{"§7Gereksinimler:", "§c• 3,000 Öldürme", "§a• 6,000 Para", "§b• 20 Saat Oyun Süresi"}),
    
    TERMİNATÖR("Terminatör", 5000, 10000, 108000, Material.NETHERITE_SWORD, "§4Terminatör", 
            new String[]{"§7Gereksinimler:", "§c• 5,000 Öldürme", "§a• 10,000 Para", "§b• 30 Saat Oyun Süresi"}),
    
    SOUL("Soul", 100000, 50000, 360000, Material.NETHER_STAR, "§dSoul", 
            new String[]{"§7Gereksinimler:", "§c• 100,000 Öldürme", "§a• 50,000 Para", "§b• 100 Saat Oyun Süresi"});
    
    private final String name;
    private final int killsRequired;
    private final double moneyRequired;
    private final long playtimeRequired; // in seconds
    private final Material icon;
    private final String displayName;
    private final String[] description;
    
    Rank(String name, int killsRequired, double moneyRequired, long playtimeRequired, 
         Material icon, String displayName, String[] description) {
        this.name = name;
        this.killsRequired = killsRequired;
        this.moneyRequired = moneyRequired;
        this.playtimeRequired = playtimeRequired;
        this.icon = icon;
        this.displayName = displayName;
        this.description = description;
    }
    
    public String getName() {
        return name;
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
    
    public Material getIcon() {
        return icon;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String[] getDescription() {
        return description;
    }
    
    public static Rank getNextRank(Rank currentRank) {
        if (currentRank == null) return SAVAŞÇI;
        
        Rank[] ranks = values();
        for (int i = 0; i < ranks.length - 1; i++) {
            if (ranks[i] == currentRank) {
                return ranks[i + 1];
            }
        }
        return null; // Already at highest rank
    }
}