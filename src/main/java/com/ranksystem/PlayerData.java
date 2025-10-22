package com.ranksystem;

import java.util.UUID;

public class PlayerData {
    
    private final UUID playerUUID;
    private String playerName;
    private int kills;
    private int money;
    private long playtime; // milisaniye cinsinden
    private Rank currentRank;
    private long lastSeen;
    
    public PlayerData(UUID playerUUID, String playerName) {
        this.playerUUID = playerUUID;
        this.playerName = playerName;
        this.kills = 0;
        this.money = 0;
        this.playtime = 0;
        this.currentRank = Rank.DEFAULT;
        this.lastSeen = System.currentTimeMillis();
    }
    
    public PlayerData(UUID playerUUID, String playerName, int kills, int money, long playtime, Rank currentRank, long lastSeen) {
        this.playerUUID = playerUUID;
        this.playerName = playerName;
        this.kills = kills;
        this.money = money;
        this.playtime = playtime;
        this.currentRank = currentRank;
        this.lastSeen = lastSeen;
    }
    
    public UUID getPlayerUUID() {
        return playerUUID;
    }
    
    public String getPlayerName() {
        return playerName;
    }
    
    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }
    
    public int getKills() {
        return kills;
    }
    
    public void setKills(int kills) {
        this.kills = kills;
    }
    
    public void addKill() {
        this.kills++;
    }
    
    public int getMoney() {
        return money;
    }
    
    public void setMoney(int money) {
        this.money = money;
    }
    
    public void addMoney(int amount) {
        this.money += amount;
    }
    
    public void removeMoney(int amount) {
        this.money = Math.max(0, this.money - amount);
    }
    
    public long getPlaytime() {
        return playtime;
    }
    
    public void setPlaytime(long playtime) {
        this.playtime = playtime;
    }
    
    public void addPlaytime(long time) {
        this.playtime += time;
    }
    
    public Rank getCurrentRank() {
        return currentRank;
    }
    
    public void setCurrentRank(Rank currentRank) {
        this.currentRank = currentRank;
    }
    
    public long getLastSeen() {
        return lastSeen;
    }
    
    public void setLastSeen(long lastSeen) {
        this.lastSeen = lastSeen;
    }
    
    public void updateLastSeen() {
        this.lastSeen = System.currentTimeMillis();
    }
    
    public boolean canUpgradeTo(Rank targetRank) {
        if (targetRank == null || targetRank == currentRank) {
            return false;
        }
        
        return kills >= targetRank.getRequiredKills() &&
               money >= targetRank.getRequiredMoney() &&
               (playtime / (1000 * 60 * 60)) >= targetRank.getRequiredPlaytime();
    }
    
    public Rank getNextAvailableRank() {
        Rank nextRank = Rank.getNextRank(currentRank);
        while (nextRank != null) {
            if (canUpgradeTo(nextRank)) {
                return nextRank;
            }
            nextRank = Rank.getNextRank(nextRank);
        }
        return null;
    }
    
    public String getFormattedPlaytime() {
        long hours = playtime / (1000 * 60 * 60);
        long minutes = (playtime % (1000 * 60 * 60)) / (1000 * 60);
        return hours + " saat " + minutes + " dakika";
    }
}