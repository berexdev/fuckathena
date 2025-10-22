package dev.rutbe.rank;

import dev.rutbe.RutbePlugin;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RankManager {
    private final RutbePlugin plugin;
    private final Map<String, Rank> ranksById = new LinkedHashMap<>(); // preserve order of config

    public RankManager(RutbePlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        ranksById.clear();
        FileConfiguration cfg = plugin.getConfig();
        List<?> list = cfg.getList("ranks");
        if (list == null) return;
        for (Object o : list) {
            if (!(o instanceof Map)) continue;
            @SuppressWarnings("unchecked")
            Map<String, Object> m = (Map<String, Object>) o;
            String id = String.valueOf(m.getOrDefault("id", ""));
            String name = String.valueOf(m.getOrDefault("display-name", id));
            int kills = Integer.parseInt(String.valueOf(m.getOrDefault("required-kills", 0)));
            double money = Double.parseDouble(String.valueOf(m.getOrDefault("required-money", 0)));
            int hours = Integer.parseInt(String.valueOf(m.getOrDefault("required-hours", 0)));
            String iconStr = String.valueOf(m.getOrDefault("icon", "STONE"));
            Material icon = Material.matchMaterial(iconStr);
            if (icon == null) icon = Material.STONE;
            Rank rank = new Rank(id, name, kills, money, hours, icon);
            ranksById.put(id, rank);
        }
    }

    public List<Rank> getRanksInOrder() {
        return new ArrayList<>(ranksById.values());
    }

    public Rank getById(String id) {
        return ranksById.get(id);
    }

    public Rank getNextRank(String currentId) {
        List<Rank> list = getRanksInOrder();
        if (list.isEmpty()) return null;
        if (currentId == null || currentId.isEmpty()) {
            return list.get(0);
        }
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equalsIgnoreCase(currentId)) {
                if (i + 1 < list.size()) return list.get(i + 1);
                return null; // already highest
            }
        }
        // if current not found, assume start
        return list.get(0);
    }
}
