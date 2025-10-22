package com.ranksystem.models;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class PlayerData {
    
    private final UUID uuid;
    private int kills;
    private long playtimeMinutes; // stored in minutes
    private long firstJoin;
    private long lastJoin;
    private Set<Rank> ownedRanks;
    
    public PlayerData(UUID uuid) {
        this.uuid = uuid;
        this.kills = 0;
        this.playtimeMinutes = 0;
        this.firstJoin = System.currentTimeMillis();
        this.lastJoin = System.currentTimeMillis();
        this.ownedRanks = new HashSet<>();
    }
    
    public UUID getUuid() {
        return uuid;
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
    
    public long getPlaytimeMinutes() {
        return playtimeMinutes;
    }
    
    public int getPlaytimeHours() {
        return (int) (playtimeMinutes / 60);
    }
    
    public void setPlaytimeMinutes(long playtimeMinutes) {
        this.playtimeMinutes = playtimeMinutes;
    }
    
    public void addPlaytime(long minutes) {
        this.playtimeMinutes += minutes;
    }
    
    public long getFirstJoin() {
        return firstJoin;
    }
    
    public void setFirstJoin(long firstJoin) {
        this.firstJoin = firstJoin;
    }
    
    public long getLastJoin() {
        return lastJoin;
    }
    
    public void setLastJoin(long lastJoin) {
        this.lastJoin = lastJoin;
    }
    
    public Set<Rank> getOwnedRanks() {
        return ownedRanks;
    }
    
    public void setOwnedRanks(Set<Rank> ownedRanks) {
        this.ownedRanks = ownedRanks;
    }
    
    public boolean hasRank(Rank rank) {
        return ownedRanks.contains(rank);
    }
    
    public void addRank(Rank rank) {
        ownedRanks.add(rank);
    }
    
    public void removeRank(Rank rank) {
        ownedRanks.remove(rank);
    }
}
