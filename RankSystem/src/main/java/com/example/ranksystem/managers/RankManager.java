package com.example.ranksystem.managers;

import com.example.ranksystem.RankSystemPlugin;
import com.example.ranksystem.models.PlayerData;
import com.example.ranksystem.models.Rank;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.*;

public class RankManager {
    private final RankSystemPlugin plugin;
    private final Map<String, Rank> ranks;
    private final List<String> rankOrder;
    
    public RankManager(RankSystemPlugin plugin) {
        this.plugin = plugin;
        this.ranks = new LinkedHashMap<>();
        this.rankOrder = new ArrayList<>();
        loadRanks();
    }
    
    private void loadRanks() {
        ConfigurationSection ranksSection = plugin.getConfig().getConfigurationSection("ranks");
        if (ranksSection == null) return;
        
        for (String rankName : ranksSection.getKeys(false)) {
            ConfigurationSection rankSection = ranksSection.getConfigurationSection(rankName);
            if (rankSection == null) continue;
            
            int kills = rankSection.getInt("kills");
            double money = rankSection.getDouble("money");
            long playtime = rankSection.getLong("playtime");
            String displayName = rankSection.getString("display-name", rankName);
            Material material = Material.valueOf(rankSection.getString("material", "STONE"));
            
            Rank rank = new Rank(rankName, kills, money, playtime, displayName, material);
            ranks.put(rankName, rank);
            rankOrder.add(rankName);
        }
    }
    
    public Map<String, Rank> getRanks() {
        return ranks;
    }
    
    public List<String> getRankOrder() {
        return rankOrder;
    }
    
    public Rank getRank(String name) {
        return ranks.get(name);
    }
    
    public String getNextRank(String currentRank) {
        if (currentRank.equals("Yok")) {
            return rankOrder.isEmpty() ? null : rankOrder.get(0);
        }
        
        int currentIndex = rankOrder.indexOf(currentRank);
        if (currentIndex == -1 || currentIndex >= rankOrder.size() - 1) {
            return null; // Maksimum rütbe
        }
        
        return rankOrder.get(currentIndex + 1);
    }
    
    public boolean checkAndUpgradeRank(Player player) {
        PlayerData playerData = plugin.getDataManager().getPlayerData(player.getUniqueId());
        double playerMoney = plugin.getEconomyManager().getBalance(player);
        
        String nextRankName = getNextRank(playerData.getCurrentRank());
        if (nextRankName == null) {
            return false; // Zaten maksimum rütbe
        }
        
        Rank nextRank = getRank(nextRankName);
        if (nextRank == null) {
            return false;
        }
        
        playerData.updatePlaytime(); // Oyun süresini güncelle
        
        if (nextRank.canUpgrade(playerData.getKills(), playerMoney, playerData.getTotalPlaytime())) {
            playerData.setCurrentRank(nextRankName);
            
            // Mesaj gönder
            String message = plugin.getConfig().getString("messages.rank-upgraded", "")
                    .replace("{rank}", nextRank.getDisplayName());
            player.sendMessage(colorize(plugin.getConfig().getString("messages.prefix", "") + message));
            
            return true;
        }
        
        return false;
    }
    
    public String colorize(String text) {
        return text.replace("&", "§");
    }
    
    public String formatTime(long seconds) {
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;
        
        return String.format("%02d:%02d:%02d", hours, minutes, secs);
    }
}