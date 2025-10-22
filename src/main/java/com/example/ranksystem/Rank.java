package com.example.ranksystem;

import org.bukkit.ChatColor;
import org.bukkit.Material;

public enum Rank {
    
    NONE("Yok", ChatColor.GRAY, Material.BARRIER, 0, 0, 0, 0),
    SAVASCI("Savaşçı", ChatColor.RED, Material.IRON_SWORD, 1000, 3000, 10, 1),
    SOVALYE("Şövalye", ChatColor.GOLD, Material.DIAMOND_SWORD, 3000, 6000, 20, 2),
    TERMINATOR("Terminatör", ChatColor.DARK_RED, Material.NETHERITE_SWORD, 5000, 10000, 30, 3),
    SOUL("Soul", ChatColor.LIGHT_PURPLE, Material.ENCHANTED_BOOK, 100000, 50000, 100, 4);
    
    private final String displayName;
    private final ChatColor color;
    private final Material icon;
    private final int requiredKills;
    private final int requiredMoney;
    private final int requiredPlaytime; // saat cinsinden
    private final int priority;
    
    Rank(String displayName, ChatColor color, Material icon, int requiredKills, int requiredMoney, int requiredPlaytime, int priority) {
        this.displayName = displayName;
        this.color = color;
        this.icon = icon;
        this.requiredKills = requiredKills;
        this.requiredMoney = requiredMoney;
        this.requiredPlaytime = requiredPlaytime;
        this.priority = priority;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public ChatColor getColor() {
        return color;
    }
    
    public Material getIcon() {
        return icon;
    }
    
    public int getRequiredKills() {
        return requiredKills;
    }
    
    public int getRequiredMoney() {
        return requiredMoney;
    }
    
    public int getRequiredPlaytime() {
        return requiredPlaytime;
    }
    
    public int getPriority() {
        return priority;
    }
    
    public String getColoredName() {
        return color + displayName;
    }
    
    public String getPrefix() {
        return color + "[" + displayName + "] ";
    }
    
    public static Rank getNextRank(Rank currentRank) {
        Rank[] ranks = values();
        for (int i = 0; i < ranks.length - 1; i++) {
            if (ranks[i] == currentRank) {
                return ranks[i + 1];
            }
        }
        return null;
    }
    
    public static Rank getRankByPriority(int priority) {
        for (Rank rank : values()) {
            if (rank.getPriority() == priority) {
                return rank;
            }
        }
        return NONE;
    }
}