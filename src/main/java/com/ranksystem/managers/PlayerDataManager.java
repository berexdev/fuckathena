package com.ranksystem.managers;

import com.ranksystem.PlayerData;
import com.ranksystem.Rank;
import com.ranksystem.RankSystem;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class PlayerDataManager {
    
    private final RankSystem plugin;
    private final Map<UUID, PlayerData> playerDataMap;
    
    public PlayerDataManager(RankSystem plugin) {
        this.plugin = plugin;
        this.playerDataMap = new HashMap<>();
    }
    
    public CompletableFuture<PlayerData> getPlayerData(UUID uuid) {
        if (playerDataMap.containsKey(uuid)) {
            return CompletableFuture.completedFuture(playerDataMap.get(uuid));
        }
        
        return plugin.getDatabaseManager().getPlayerData(uuid).thenApply(playerData -> {
            if (playerData != null) {
                playerDataMap.put(uuid, playerData);
                return playerData;
            } else {
                // Yeni oyuncu için varsayılan veri oluştur
                PlayerData newPlayerData = new PlayerData(uuid, Bukkit.getOfflinePlayer(uuid).getName());
                playerDataMap.put(uuid, newPlayerData);
                savePlayerData(newPlayerData);
                return newPlayerData;
            }
        });
    }
    
    public void savePlayerData(PlayerData playerData) {
        playerDataMap.put(playerData.getPlayerUUID(), playerData);
        plugin.getDatabaseManager().savePlayerData(playerData);
    }
    
    public void removePlayerData(UUID uuid) {
        playerDataMap.remove(uuid);
    }
    
    public void addKill(UUID uuid) {
        getPlayerData(uuid).thenAccept(playerData -> {
            playerData.addKill();
            savePlayerData(playerData);
            checkRankUpgrade(playerData);
        });
    }
    
    public void addMoney(UUID uuid, int amount) {
        getPlayerData(uuid).thenAccept(playerData -> {
            playerData.addMoney(amount);
            savePlayerData(playerData);
            checkRankUpgrade(playerData);
        });
    }
    
    public void removeMoney(UUID uuid, int amount) {
        getPlayerData(uuid).thenAccept(playerData -> {
            playerData.removeMoney(amount);
            savePlayerData(playerData);
        });
    }
    
    public void updatePlaytime(UUID uuid, long additionalTime) {
        getPlayerData(uuid).thenAccept(playerData -> {
            playerData.addPlaytime(additionalTime);
            savePlayerData(playerData);
            checkRankUpgrade(playerData);
        });
    }
    
    private void checkRankUpgrade(PlayerData playerData) {
        Rank nextRank = playerData.getNextAvailableRank();
        if (nextRank != null) {
            playerData.setCurrentRank(nextRank);
            savePlayerData(playerData);
            
            Player player = Bukkit.getPlayer(playerData.getPlayerUUID());
            if (player != null) {
                player.sendMessage("§a§lTebrikler! §e" + nextRank.getDisplayName() + " §arütbesine yükseldiniz!");
                player.sendMessage("§7Gerekli öldürme: §c" + nextRank.getRequiredKills());
                player.sendMessage("§7Gerekli para: §6" + nextRank.getRequiredMoney());
                player.sendMessage("§7Gerekli oyun süresi: §b" + nextRank.getRequiredPlaytime() + " saat");
            }
        }
    }
    
    public boolean canUpgradeRank(UUID uuid, Rank targetRank) {
        PlayerData playerData = playerDataMap.get(uuid);
        if (playerData == null) return false;
        return playerData.canUpgradeTo(targetRank);
    }
    
    public void upgradePlayerRank(UUID uuid, Rank newRank) {
        getPlayerData(uuid).thenAccept(playerData -> {
            if (playerData.canUpgradeTo(newRank)) {
                playerData.setCurrentRank(newRank);
                savePlayerData(playerData);
                
                Player player = Bukkit.getPlayer(uuid);
                if (player != null) {
                    player.sendMessage("§a§lTebrikler! §e" + newRank.getDisplayName() + " §arütbesine yükseldiniz!");
                }
            }
        });
    }
}