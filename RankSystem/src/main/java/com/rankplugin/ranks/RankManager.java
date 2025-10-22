package com.rankplugin.ranks;

import com.rankplugin.RankPlugin;
import com.rankplugin.data.PlayerData;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.*;

public class RankManager {
    
    private final RankPlugin plugin;
    private final Map<String, Rank> ranks;
    private final List<Rank> sortedRanks;
    
    public RankManager(RankPlugin plugin) {
        this.plugin = plugin;
        this.ranks = new HashMap<>();
        this.sortedRanks = new ArrayList<>();
        loadRanks();
    }
    
    private void loadRanks() {
        ConfigurationSection ranksSection = plugin.getConfig().getConfigurationSection("ranks");
        
        if (ranksSection == null) {
            plugin.getLogger().warning("No ranks found in config!");
            return;
        }
        
        for (String rankId : ranksSection.getKeys(false)) {
            ConfigurationSection rankSection = ranksSection.getConfigurationSection(rankId);
            
            if (rankSection == null) continue;
            
            String name = rankSection.getString("name", rankId);
            String prefix = rankSection.getString("prefix", "[" + rankId + "]");
            int priority = rankSection.getInt("priority", 0);
            
            Rank.RankRequirements requirements = null;
            if (rankSection.contains("requirements")) {
                ConfigurationSection reqSection = rankSection.getConfigurationSection("requirements");
                if (reqSection != null) {
                    int kills = reqSection.getInt("kills", 0);
                    double money = reqSection.getDouble("money", 0.0);
                    int playtime = reqSection.getInt("playtime", 0);
                    requirements = new Rank.RankRequirements(kills, money, playtime);
                }
            }
            
            Rank rank = new Rank(rankId, name, prefix, priority, requirements);
            ranks.put(rankId, rank);
            sortedRanks.add(rank);
        }
        
        // Sort ranks by priority
        sortedRanks.sort(Comparator.comparingInt(Rank::getPriority));
        
        plugin.getLogger().info("Loaded " + ranks.size() + " ranks!");
    }
    
    public Rank getRank(String rankId) {
        return ranks.get(rankId);
    }
    
    public Rank getPlayerRank(PlayerData playerData) {
        return ranks.get(playerData.getCurrentRank());
    }
    
    public Rank getNextRank(Rank currentRank) {
        int currentIndex = sortedRanks.indexOf(currentRank);
        if (currentIndex >= 0 && currentIndex < sortedRanks.size() - 1) {
            return sortedRanks.get(currentIndex + 1);
        }
        return null;
    }
    
    public boolean isMaxRank(Rank rank) {
        return sortedRanks.indexOf(rank) == sortedRanks.size() - 1;
    }
    
    public boolean canRankUp(PlayerData playerData) {
        Rank currentRank = getPlayerRank(playerData);
        Rank nextRank = getNextRank(currentRank);
        
        if (nextRank == null || !nextRank.hasRequirements()) {
            return false;
        }
        
        return meetsRequirements(playerData, nextRank.getRequirements());
    }
    
    public boolean meetsRequirements(PlayerData playerData, Rank.RankRequirements requirements) {
        if (requirements == null) return true;
        
        // Update player money from economy
        if (plugin.getEconomyHook().isEnabled()) {
            Player player = plugin.getServer().getPlayer(playerData.getUuid());
            if (player != null) {
                playerData.setMoney(plugin.getEconomyHook().getBalance(player));
            }
        }
        
        return playerData.getKills() >= requirements.getKills() &&
               playerData.getMoney() >= requirements.getMoney() &&
               playerData.getPlaytimeHours() >= requirements.getPlaytimeHours();
    }
    
    public RankUpResult rankUp(Player player) {
        PlayerData playerData = plugin.getDataManager().getPlayerData(player.getUniqueId());
        if (playerData == null) {
            return new RankUpResult(false, "Player data not found!");
        }
        
        // Update playtime before checking
        plugin.getDataManager().updatePlaytime(player.getUniqueId());
        
        Rank currentRank = getPlayerRank(playerData);
        Rank nextRank = getNextRank(currentRank);
        
        if (nextRank == null) {
            return new RankUpResult(false, plugin.getConfigManager().getMessage("max-rank-reached"));
        }
        
        if (!nextRank.hasRequirements() || !meetsRequirements(playerData, nextRank.getRequirements())) {
            return new RankUpResult(false, plugin.getConfigManager().getMessage("rank-up-fail"));
        }
        
        // Set new rank
        playerData.setCurrentRank(nextRank.getId());
        plugin.getDataManager().savePlayerData(playerData);
        
        String message = plugin.getConfigManager().getMessage("rank-up-success")
                .replace("%rank%", nextRank.getName());
        
        return new RankUpResult(true, message);
    }
    
    public List<Rank> getAllRanks() {
        return new ArrayList<>(sortedRanks);
    }
    
    public static class RankUpResult {
        private final boolean success;
        private final String message;
        
        public RankUpResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public String getMessage() {
            return message;
        }
    }
}