package dev.rutbe.listener;

import dev.rutbe.data.PlayerData;
import dev.rutbe.data.PlayerDataStore;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class StatsListener implements Listener {

    private final PlayerDataStore store;

    public StatsListener(PlayerDataStore store) {
        this.store = store;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        PlayerData data = store.get(p.getUniqueId());
        data.setLastKnownName(p.getName());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        store.save();
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent e) {
        if (e.getEntity().getKiller() instanceof Player) {
            Player killer = e.getEntity().getKiller();
            PlayerData data = store.get(killer.getUniqueId());
            data.addKill();
        }
    }
}
