package com.example.rutbe;

import org.bukkit.Bukkit;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class StatsManager implements Listener {
    private final RutbePlugin plugin;

    private final Map<UUID, Integer> kills = new HashMap<>();
    private final Map<UUID, Long> sessionJoinMillis = new HashMap<>();
    private final Map<UUID, Long> totalPlayMillis = new HashMap<>();

    public StatsManager(RutbePlugin plugin) {
        this.plugin = plugin;
        // preload online players on reload
        for (Player p : Bukkit.getOnlinePlayers()) {
            sessionJoinMillis.put(p.getUniqueId(), System.currentTimeMillis());
            kills.put(p.getUniqueId(), p.getStatistic(Statistic.PLAYER_KILLS));
            totalPlayMillis.putIfAbsent(p.getUniqueId(), 0L);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        sessionJoinMillis.put(p.getUniqueId(), System.currentTimeMillis());
        kills.put(p.getUniqueId(), p.getStatistic(Statistic.PLAYER_KILLS));
        totalPlayMillis.putIfAbsent(p.getUniqueId(), 0L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player p = e.getPlayer();
        long joined = sessionJoinMillis.getOrDefault(p.getUniqueId(), System.currentTimeMillis());
        long session = System.currentTimeMillis() - joined;
        totalPlayMillis.merge(p.getUniqueId(), session, Long::sum);
        sessionJoinMillis.remove(p.getUniqueId());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        if (e.getEntity().getKiller() != null) {
            Player killer = e.getEntity().getKiller();
            kills.merge(killer.getUniqueId(), 1, Integer::sum);
        }
    }

    public int getKills(UUID uuid) {
        return kills.getOrDefault(uuid, 0);
    }

    public long getPlayTimeHours(UUID uuid) {
        long total = totalPlayMillis.getOrDefault(uuid, 0L);
        Long joined = sessionJoinMillis.get(uuid);
        if (joined != null) {
            total += (System.currentTimeMillis() - joined);
        }
        return total / 1000 / 60 / 60;
    }
}
