package com.rankSystem.managers;

import com.rankSystem.RankSystemPlugin;
import com.rankSystem.models.PlayerData;
import com.rankSystem.models.Rank;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class RankManager {
    private final RankSystemPlugin plugin;
    
    public RankManager(RankSystemPlugin plugin) {
        this.plugin = plugin;
    }
    
    public boolean canPromoteToRank(Player player, Rank rank) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        double balance = plugin.getEconomy().getBalance(player);
        
        return data.getKills() >= rank.getKillsRequired() &&
               balance >= rank.getMoneyRequired() &&
               data.getPlaytimeSeconds() >= rank.getPlaytimeRequired();
    }
    
    public boolean promotePlayer(Player player, Rank rank) {
        if (!canPromoteToRank(player, rank)) {
            return false;
        }
        
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        // Check if player already has this rank or higher
        if (data.getCurrentRank() != null) {
            Rank[] ranks = Rank.values();
            for (int i = 0; i < ranks.length; i++) {
                if (ranks[i] == data.getCurrentRank()) {
                    for (int j = i; j < ranks.length; j++) {
                        if (ranks[j] == rank) {
                            player.sendMessage("§cZaten bu rütbeye sahipsin veya daha yüksek bir rütben var!");
                            return false;
                        }
                    }
                    break;
                }
            }
        }
        
        // Withdraw money
        if (!plugin.getEconomy().withdrawPlayer(player, rank.getMoneyRequired()).transactionSuccess()) {
            player.sendMessage("§cYeterli paran yok!");
            return false;
        }
        
        // Set new rank
        data.setCurrentRank(rank);
        plugin.getDataManager().savePlayerData(data);
        
        // Announce promotion
        announcePromotion(player, rank);
        
        // Play sound and effects
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
        
        return true;
    }
    
    private void announcePromotion(Player player, Rank rank) {
        String message = String.format("§6§l[RÜTBE] §f%s §7oyuncusu §f%s §7rütbesine terfi etti!", 
                                     player.getName(), rank.getDisplayName());
        
        Bukkit.broadcastMessage(message);
        
        player.sendMessage("§a§l▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
        player.sendMessage("§f");
        player.sendMessage("§6§l                    TERFİ!");
        player.sendMessage("§f");
        player.sendMessage("§7                Yeni Rütben: " + rank.getDisplayName());
        player.sendMessage("§f");
        player.sendMessage("§a§l▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
    }
    
    public Rank getNextAvailableRank(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        return Rank.getNextRank(data.getCurrentRank());
    }
    
    public String getRankProgress(Player player, Rank rank) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        double balance = plugin.getEconomy().getBalance(player);
        
        StringBuilder progress = new StringBuilder();
        progress.append("§7İlerleme:\n");
        
        // Kills progress
        int killsProgress = Math.min(data.getKills(), rank.getKillsRequired());
        String killsColor = data.getKills() >= rank.getKillsRequired() ? "§a" : "§c";
        progress.append(String.format("§c⚔ Öldürme: %s%d§7/%d\n", killsColor, killsProgress, rank.getKillsRequired()));
        
        // Money progress
        double moneyProgress = Math.min(balance, rank.getMoneyRequired());
        String moneyColor = balance >= rank.getMoneyRequired() ? "§a" : "§c";
        progress.append(String.format("§a$ Para: %s%.0f§7/%.0f\n", moneyColor, moneyProgress, rank.getMoneyRequired()));
        
        // Playtime progress
        long playtimeProgress = Math.min(data.getPlaytimeSeconds(), rank.getPlaytimeRequired());
        String playtimeColor = data.getPlaytimeSeconds() >= rank.getPlaytimeRequired() ? "§a" : "§c";
        long requiredHours = rank.getPlaytimeRequired() / 3600;
        long currentHours = playtimeProgress / 3600;
        progress.append(String.format("§b⏰ Süre: %s%d§7/%d saat", playtimeColor, currentHours, requiredHours));
        
        return progress.toString();
    }
}