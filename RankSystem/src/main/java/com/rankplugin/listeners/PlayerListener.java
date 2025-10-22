package com.rankplugin.listeners;

import com.rankplugin.RankPlugin;
import com.rankplugin.data.PlayerData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerListener implements Listener {
    
    private final RankPlugin plugin;
    
    public PlayerListener(RankPlugin plugin) {
        this.plugin = plugin;
        
        // Schedule auto-save task every 5 minutes
        plugin.getServer().getScheduler().runTaskTimerAsynchronously(plugin, 
                () -> plugin.getDataManager().saveAllPlayerData(), 6000L, 6000L);
    }
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        
        // Load player data asynchronously
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            plugin.getDataManager().loadPlayerData(player);
        });
    }
    
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        
        // Save player data asynchronously
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            plugin.getDataManager().saveAndRemovePlayerData(player.getUniqueId());
        });
    }
    
    @EventHandler
    public void onPlayerKill(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        
        if (killer == null || killer.equals(victim)) {
            return;
        }
        
        PlayerData killerData = plugin.getDataManager().getPlayerData(killer.getUniqueId());
        if (killerData != null) {
            killerData.addKill();
            
            // Send action bar notification
            killer.sendActionBar("§a+1 Öldürme §7(Toplam: §f" + killerData.getKills() + "§7)");
        }
    }
}