package com.rankplugin.ranks;

import org.bukkit.ChatColor;

public class Rank {
    
    private final String id;
    private final String name;
    private final String prefix;
    private final int priority;
    private final RankRequirements requirements;
    
    public Rank(String id, String name, String prefix, int priority, RankRequirements requirements) {
        this.id = id;
        this.name = ChatColor.translateAlternateColorCodes('&', name);
        this.prefix = ChatColor.translateAlternateColorCodes('&', prefix);
        this.priority = priority;
        this.requirements = requirements;
    }
    
    public String getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public String getPrefix() {
        return prefix;
    }
    
    public int getPriority() {
        return priority;
    }
    
    public RankRequirements getRequirements() {
        return requirements;
    }
    
    public boolean hasRequirements() {
        return requirements != null;
    }
    
    public static class RankRequirements {
        private final int kills;
        private final double money;
        private final int playtimeHours;
        
        public RankRequirements(int kills, double money, int playtimeHours) {
            this.kills = kills;
            this.money = money;
            this.playtimeHours = playtimeHours;
        }
        
        public int getKills() {
            return kills;
        }
        
        public double getMoney() {
            return money;
        }
        
        public int getPlaytimeHours() {
            return playtimeHours;
        }
    }
}