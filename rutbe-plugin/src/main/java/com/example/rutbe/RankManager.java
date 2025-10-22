package com.example.rutbe;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

public final class RankManager {
    private final RutbePlugin plugin;
    private final Map<Rank, RankDefinition> definitions = new EnumMap<>(Rank.class);

    public RankManager(RutbePlugin plugin) {
        this.plugin = plugin;
        loadDefinitions();
    }

    private void loadDefinitions() {
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("ranks");
        if (section == null) return;
        for (String key : section.getKeys(false)) {
            Rank rank = Rank.valueOf(key);
            String display = section.getString(key + ".display", rank.name());
            int kills = section.getInt(key + ".required.kills");
            double money = section.getDouble(key + ".required.money");
            long hours = section.getLong(key + ".required.hours");
            definitions.put(rank, new RankDefinition(rank, display, kills, money, hours));
        }
    }

    public RankDefinition getDefinition(Rank rank) {
        return definitions.get(rank);
    }

    public Optional<Rank> getNextRank(Rank current) {
        switch (current) {
            case SAVASCI: return Optional.of(Rank.SOVALYE);
            case SOVALYE: return Optional.of(Rank.TERMINATOR);
            case TERMINATOR: return Optional.of(Rank.SOUL);
            default: return Optional.empty();
        }
    }

    public boolean canPromote(Player player, Rank target, StatsManager stats) {
        RankDefinition def = definitions.get(target);
        if (def == null) return false;
        int kills = stats.getKills(player.getUniqueId());
        double money = plugin.getEconomy().getBalance(player);
        long hours = stats.getPlayTimeHours(player.getUniqueId());
        return kills >= def.getRequiredKills() && money >= def.getRequiredMoney() && hours >= def.getRequiredHours();
    }

    public void promote(Player player, Rank target) {
        plugin.getPermission().playerAddGroup(player, target.name());
    }
}
