package com.rankSystem.models;

import java.util.UUID;

public class PlayerData {
    private final UUID playerId;
    private int kills;
    private long playtimeSeconds;
    private Rank currentRank;
    private long firstJoin;
    private long lastSeen;
    
    public PlayerData(UUID playerId) {
        this.playerId = playerId;
        this.kills = 0;
        this.playtimeSeconds = 0;
        this.currentRank = null;
        this.firstJoin = System.currentTimeMillis();
        this.lastSeen = System.currentTimeMillis();
    }
    
    public PlayerData(UUID playerId, int kills, long playtimeSeconds, Rank currentRank, 
                     long firstJoin, long lastSeen) {
        this.playerId = playerId;
        this.kills = kills;
        this.playtimeSeconds = playtimeSeconds;
        this.currentRank = currentRank;
        this.firstJoin = firstJoin;
        this.lastSeen = lastSeen;
    }
    
    public UUID getPlayerId() {
        return playerId;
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
    
    public long getPlaytimeSeconds() {
        return playtimeSeconds;
    }
    
    public void setPlaytimeSeconds(long playtimeSeconds) {
        this.playtimeSeconds = playtimeSeconds;
    }
    
    public void addPlaytime(long seconds) {
        this.playtimeSeconds += seconds;
    }
    
    public Rank getCurrentRank() {
        return currentRank;
    }
    
    public void setCurrentRank(Rank currentRank) {
        this.currentRank = currentRank;
    }
    
    public long getFirstJoin() {
        return firstJoin;
    }
    
    public void setFirstJoin(long firstJoin) {
        this.firstJoin = firstJoin;
    }
    
    public long getLastSeen() {
        return lastSeen;
    }
    
    public void setLastSeen(long lastSeen) {
        this.lastSeen = lastSeen;
    }
    
    public String getFormattedPlaytime() {
        long hours = playtimeSeconds / 3600;
        long minutes = (playtimeSeconds % 3600) / 60;
        return String.format("%d saat %d dakika", hours, minutes);
    }
}