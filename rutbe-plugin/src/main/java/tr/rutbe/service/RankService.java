package tr.rutbe.service;

import org.bukkit.OfflinePlayer;
import tr.rutbe.model.Rank;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

public class RankService {
    private final Map<Rank, String> groupNames = new EnumMap<>(Rank.class);
    private final HookService hookService;
    private final StatsService statsService;

    public RankService(HookService hookService, StatsService statsService) {
        this.hookService = hookService;
        this.statsService = statsService;
        groupNames.put(Rank.SAVASCI, "savasci");
        groupNames.put(Rank.SOVALYE, "sovalye");
        groupNames.put(Rank.TERMINATOR, "terminator");
        groupNames.put(Rank.SOUL, "soul");
    }

    public boolean canPurchase(OfflinePlayer player, Rank rank) {
        int kills = statsService.getKills(player);
        long hours = statsService.getPlaytimeHours(player);
        double money = hookService.getBalance(player);
        return kills >= rank.getRequiredKills()
                && hours >= rank.getRequiredHours()
                && money >= rank.getRequiredMoney();
    }

    public boolean purchase(OfflinePlayer player, Rank rank) {
        if (!canPurchase(player, rank)) return false;
        if (!hookService.withdraw(player, rank.getRequiredMoney())) return false;
        assignRank(player, rank);
        return true;
    }

    public void assignRank(OfflinePlayer player, Rank rank) {
        String group = groupNames.get(rank);
        if (group != null) hookService.addGroup(player, group);
    }

    public Optional<Rank> nextRank(Optional<Rank> current) {
        if (current.isEmpty()) return Optional.of(Rank.SAVASCI);
        Rank r = current.get();
        return switch (r) {
            case SAVASCI -> Optional.of(Rank.SOVALYE);
            case SOVALYE -> Optional.of(Rank.TERMINATOR);
            case TERMINATOR -> Optional.of(Rank.SOUL);
            case SOUL -> Optional.empty();
        };
    }
}
