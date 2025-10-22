package com.bilmem.ranksystem.models;

import java.util.UUID;

public class PlayerData {
    
    private final UUID playerId;
    private String playerName;
    private int kills;
    private int money;
    private int playtime; // dakika cinsinden
    private String currentRank;
    private long lastLogin;
    
    public PlayerData(UUID playerId, String playerName) {
        this.playerId = playerId;
        this.playerName = playerName;
        this.kills = 0;
        this.money = 0;
        this.playtime = 0;
        this.currentRank = "none";
        this.lastLogin = System.currentTimeMillis();
    }
    
    public PlayerData(UUID playerId, String playerName, int kills, int money, 
                     int playtime, String currentRank, long lastLogin) {
        this.playerId = playerId;
        this.playerName = playerName;
        this.kills = kills;
        this.money = money;
        this.playtime = playtime;
        this.currentRank = currentRank;
        this.lastLogin = lastLogin;
    }
    
    public UUID getPlayerId() {
        return playerId;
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
    
    public void addKills(int amount) {
        this.kills += amount;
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
    
    public int getPlaytime() {
        return playtime;
    }
    
    public void setPlaytime(int playtime) {
        this.playtime = playtime;
    }
    
    public void addPlaytime(int minutes) {
        this.playtime += minutes;
    }
    
    public int getPlaytimeInHours() {
        return playtime / 60;
    }
    
    public String getCurrentRank() {
        return currentRank;
    }
    
    public void setCurrentRank(String currentRank) {
        this.currentRank = currentRank;
    }
    
    public long getLastLogin() {
        return lastLogin;
    }
    
    public void setLastLogin(long lastLogin) {
        this.lastLogin = lastLogin;
    }
    
    public void updateLastLogin() {
        this.lastLogin = System.currentTimeMillis();
    }
    
    public String getFormattedPlaytime() {
        int hours = playtime / 60;
        int minutes = playtime % 60;
        return hours + " saat " + minutes + " dakika";
    }
}