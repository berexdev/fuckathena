package com.server.ranksystem.data;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class PlayerData {
    
    private final UUID uuid;
    private int kills;
    private long playtime; // saniye cinsinden / in seconds
    private long lastJoin;
    private final Set<String> unlockedRanks;
    
    public PlayerData(UUID uuid) {
        this.uuid = uuid;
        this.kills = 0;
        this.playtime = 0;
        this.lastJoin = System.currentTimeMillis();
        this.unlockedRanks = new HashSet<>();
    }
    
    public PlayerData(UUID uuid, int kills, long playtime, Set<String> unlockedRanks) {
        this.uuid = uuid;
        this.kills = kills;
        this.playtime = playtime;
        this.lastJoin = System.currentTimeMillis();
        this.unlockedRanks = unlockedRanks != null ? new HashSet<>(unlockedRanks) : new HashSet<>();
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
    
    public long getLastJoin() {
        return lastJoin;
    }
    
    public void setLastJoin(long lastJoin) {
        this.lastJoin = lastJoin;
    }
    
    public void updatePlaytime() {
        long now = System.currentTimeMillis();
        long sessionTime = (now - lastJoin) / 1000; // Convert to seconds
        addPlaytime(sessionTime);
        lastJoin = now;
    }
    
    public Set<String> getUnlockedRanks() {
        return new HashSet<>(unlockedRanks);
    }
    
    public boolean hasRank(String rankName) {
        return unlockedRanks.contains(rankName);
    }
    
    public void unlockRank(String rankName) {
        unlockedRanks.add(rankName);
    }
}
