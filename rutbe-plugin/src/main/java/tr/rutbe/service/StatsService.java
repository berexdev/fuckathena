package tr.rutbe.service;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple in-memory stats store for kills and playtime.
 * Replace with your actual stats provider if available.
 */
public class StatsService {
    private final ConcurrentHashMap<UUID, Integer> playerKills = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Long> joinTimes = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Long> accumulatedPlayMillis = new ConcurrentHashMap<>();

    public void handleJoin(Player player) {
        joinTimes.put(player.getUniqueId(), System.currentTimeMillis());
    }

    public void handleQuit(Player player) {
        UUID id = player.getUniqueId();
        Long joined = joinTimes.remove(id);
        if (joined != null) {
            long session = System.currentTimeMillis() - joined;
            accumulatedPlayMillis.merge(id, session, Long::sum);
        }
    }

    public void addKill(Player killer) {
        playerKills.merge(killer.getUniqueId(), 1, Integer::sum);
    }

    public int getKills(OfflinePlayer offlinePlayer) {
        return playerKills.getOrDefault(offlinePlayer.getUniqueId(), 0);
    }

    public long getPlaytimeHours(OfflinePlayer offlinePlayer) {
        long total = accumulatedPlayMillis.getOrDefault(offlinePlayer.getUniqueId(), 0L);
        // Include current online session if present
        if (offlinePlayer.isOnline()) {
            Long joined = joinTimes.get(offlinePlayer.getUniqueId());
            if (joined != null) total += System.currentTimeMillis() - joined;
        }
        return total / (1000L * 60 * 60);
    }
}
