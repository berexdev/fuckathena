package com.server.ranksystem.rank;

import com.server.ranksystem.RankSystem;
import org.bukkit.configuration.ConfigurationSection;

import java.util.*;

public class RankManager {
    
    private final RankSystem plugin;
    private final Map<String, Rank> ranks;
    
    public RankManager(RankSystem plugin) {
        this.plugin = plugin;
        this.ranks = new LinkedHashMap<>();
        loadRanks();
    }
    
    private void loadRanks() {
        ConfigurationSection ranksSection = plugin.getConfig().getConfigurationSection("ranks");
        if (ranksSection == null) {
            plugin.getLogger().warning("Config dosyasında rütbe bulunamadı!");
            return;
        }
        
        List<Rank> rankList = new ArrayList<>();
        
        for (String rankName : ranksSection.getKeys(false)) {
            ConfigurationSection rankSection = ranksSection.getConfigurationSection(rankName);
            if (rankSection == null) continue;
            
            String displayName = rankSection.getString("display_name", rankName);
            int killsRequired = rankSection.getInt("kills_required", 0);
            double moneyRequired = rankSection.getDouble("money_required", 0);
            long playtimeRequired = rankSection.getLong("playtime_required", 0);
            String permission = rankSection.getString("permission", "");
            int order = rankSection.getInt("order", 0);
            
            Rank rank = new Rank(rankName, displayName, killsRequired, moneyRequired, 
                               playtimeRequired, permission, order);
            rankList.add(rank);
        }
        
        // Sıraya göre sırala / Sort by order
        rankList.sort(Comparator.comparingInt(Rank::getOrder));
        
        for (Rank rank : rankList) {
            ranks.put(rank.getName(), rank);
        }
        
        plugin.getLogger().info(ranks.size() + " rütbe yüklendi!");
    }
    
    public Rank getRank(String name) {
        return ranks.get(name);
    }
    
    public Collection<Rank> getAllRanks() {
        return ranks.values();
    }
    
    public Map<String, Rank> getRanksMap() {
        return new LinkedHashMap<>(ranks);
    }
}
