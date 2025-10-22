package dev.rutbe.listener;

import dev.rutbe.RutbePlugin;
import dev.rutbe.data.PlayerData;
import dev.rutbe.data.PlayerDataStore;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Map;
import java.util.UUID;

public class PlaytimeListener implements Listener {

    private final RutbePlugin plugin;
    private final PlayerDataStore store;

    public PlaytimeListener(RutbePlugin plugin, PlayerDataStore store) {
        this.plugin = plugin;
        this.store = store;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        Map<UUID, Long> sessions = plugin.getSessionStartByPlayer();
        sessions.put(p.getUniqueId(), System.currentTimeMillis());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player p = e.getPlayer();
        Map<UUID, Long> sessions = plugin.getSessionStartByPlayer();
        Long start = sessions.remove(p.getUniqueId());
        if (start != null) {
            long delta = System.currentTimeMillis() - start;
            PlayerData data = store.get(p.getUniqueId());
            data.addPlaytimeMillis(delta);
            store.save();
        }
    }
}
