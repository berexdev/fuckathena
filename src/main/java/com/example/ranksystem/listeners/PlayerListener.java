package com.example.ranksystem.listeners;

import com.example.ranksystem.RankSystem;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerListener implements Listener {
    
    private final RankSystem plugin;
    
    public PlayerListener(RankSystem plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.getPlayerDataManager().onPlayerJoin(player);
        
        // Rütbe prefix'ini güncelle
        updatePlayerDisplayName(player);
    }
    
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        plugin.getPlayerDataManager().onPlayerQuit(player);
    }
    
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (event.getEntity().getKiller() instanceof Player) {
            Player killer = event.getEntity().getKiller();
            plugin.getPlayerDataManager().addKill(killer);
        }
    }
    
    private void updatePlayerDisplayName(Player player) {
        var data = plugin.getPlayerDataManager().getPlayerData(player);
        if (data != null) {
            String displayName = data.getCurrentRank().getPrefix() + player.getName();
            player.setDisplayName(displayName);
            player.setPlayerListName(displayName);
        }
    }
}