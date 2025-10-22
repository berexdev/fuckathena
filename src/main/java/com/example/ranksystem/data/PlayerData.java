package com.example.ranksystem.data;

import com.example.ranksystem.Rank;
import org.bukkit.entity.Player;

import java.util.UUID;

public class PlayerData {
    
    private final UUID playerUUID;
    private String playerName;
    private int kills;
    private int money;
    private long playtime; // milisaniye cinsinden
    private Rank currentRank;
    private long lastLogin;
    
    public PlayerData(UUID playerUUID, String playerName) {
        this.playerUUID = playerUUID;
        this.playerName = playerName;
        this.kills = 0;
        this.money = 0;
        this.playtime = 0;
        this.currentRank = Rank.NONE;
        this.lastLogin = System.currentTimeMillis();
    }
    
    public PlayerData(UUID playerUUID, String playerName, int kills, int money, long playtime, Rank currentRank) {
        this.playerUUID = playerUUID;
        this.playerName = playerName;
        this.kills = kills;
        this.money = money;
        this.playtime = playtime;
        this.currentRank = currentRank;
        this.lastLogin = System.currentTimeMillis();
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
    
    public long getPlaytime() {
        return playtime;
    }
    
    public void setPlaytime(long playtime) {
        this.playtime = playtime;
    }
    
    public void addPlaytime(long amount) {
        this.playtime += amount;
    }
    
    public long getPlaytimeInHours() {
        return playtime / (1000 * 60 * 60);
    }
    
    public Rank getCurrentRank() {
        return currentRank;
    }
    
    public void setCurrentRank(Rank currentRank) {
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
    
    public void updatePlaytime() {
        long currentTime = System.currentTimeMillis();
        long timeDiff = currentTime - lastLogin;
        addPlaytime(timeDiff);
        lastLogin = currentTime;
    }
    
    public boolean canUpgradeTo(Rank targetRank) {
        if (targetRank == Rank.NONE || targetRank.getPriority() <= currentRank.getPriority()) {
            return false;
        }
        
        return kills >= targetRank.getRequiredKills() &&
               money >= targetRank.getRequiredMoney() &&
               getPlaytimeInHours() >= targetRank.getRequiredPlaytime();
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
    
    public boolean upgradeToNextRank() {
        Rank nextRank = getNextAvailableRank();
        if (nextRank != null) {
            currentRank = nextRank;
            return true;
        }
        return false;
    }
}