package com.rankplugin.data;

import java.util.UUID;

public class PlayerData {
    
    private final UUID uuid;
    private String playerName;
    private String currentRank;
    private int kills;
    private double money;
    private long playtime; // in seconds
    private long lastSeen;
    
    public PlayerData(UUID uuid, String playerName) {
        this.uuid = uuid;
        this.playerName = playerName;
        this.currentRank = "default";
        this.kills = 0;
        this.money = 0.0;
        this.playtime = 0;
        this.lastSeen = System.currentTimeMillis();
    }
    
    // Getters and Setters
    public UUID getUuid() {
        return uuid;
    }
    
    public String getPlayerName() {
        return playerName;
    }
    
    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }
    
    public String getCurrentRank() {
        return currentRank;
    }
    
    public void setCurrentRank(String currentRank) {
        this.currentRank = currentRank;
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
    
    public double getMoney() {
        return money;
    }
    
    public void setMoney(double money) {
        this.money = money;
    }
    
    public long getPlaytime() {
        return playtime;
    }
    
    public void setPlaytime(long playtime) {
        this.playtime = playtime;
    }
    
    public void addPlaytime(long seconds) {
        this.playtime += seconds;
    }
    
    public long getPlaytimeHours() {
        return playtime / 3600;
    }
    
    public long getLastSeen() {
        return lastSeen;
    }
    
    public void setLastSeen(long lastSeen) {
        this.lastSeen = lastSeen;
    }
}