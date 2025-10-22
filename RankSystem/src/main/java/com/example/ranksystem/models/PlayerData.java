package com.example.ranksystem.models;

import java.util.UUID;

public class PlayerData {
    private final UUID uuid;
    private String currentRank;
    private int kills;
    private long totalPlaytime;
    private long sessionStartTime;
    
    public PlayerData(UUID uuid) {
        this.uuid = uuid;
        this.currentRank = "Yok";
        this.kills = 0;
        this.totalPlaytime = 0;
        this.sessionStartTime = System.currentTimeMillis();
    }
    
    public PlayerData(UUID uuid, String currentRank, int kills, long totalPlaytime) {
        this.uuid = uuid;
        this.currentRank = currentRank;
        this.kills = kills;
        this.totalPlaytime = totalPlaytime;
        this.sessionStartTime = System.currentTimeMillis();
    }
    
    public UUID getUuid() {
        return uuid;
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
    
    public long getTotalPlaytime() {
        return totalPlaytime;
    }
    
    public void setTotalPlaytime(long totalPlaytime) {
        this.totalPlaytime = totalPlaytime;
    }
    
    public void updatePlaytime() {
        long currentTime = System.currentTimeMillis();
        this.totalPlaytime += (currentTime - sessionStartTime) / 1000; // Saniye cinsinden
        this.sessionStartTime = currentTime;
    }
    
    public void startSession() {
        this.sessionStartTime = System.currentTimeMillis();
    }
}