package com.ranksystem.listeners;

import com.ranksystem.RankSystem;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerListener implements Listener {
    
    private final RankSystem plugin;
    private final long[] playerJoinTimes;
    
    public PlayerListener(RankSystem plugin) {
        this.plugin = plugin;
        this.playerJoinTimes = new long[1000]; // Maksimum 1000 oyuncu için
    }
    
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        playerJoinTimes[player.getEntityId() % 1000] = System.currentTimeMillis();
        
        // Oyuncu verilerini yükle
        plugin.getPlayerDataManager().getPlayerData(player.getUniqueId()).thenAccept(playerData -> {
            if (playerData != null) {
                playerData.setPlayerName(player.getName());
                playerData.updateLastSeen();
                plugin.getPlayerDataManager().savePlayerData(playerData);
            }
        });
    }
    
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        long joinTime = playerJoinTimes[player.getEntityId() % 1000];
        long sessionTime = System.currentTimeMillis() - joinTime;
        
        // Oyun süresini güncelle
        plugin.getPlayerDataManager().updatePlaytime(player.getUniqueId(), sessionTime);
        
        // Oyuncu verilerini kaydet
        plugin.getPlayerDataManager().getPlayerData(player.getUniqueId()).thenAccept(playerData -> {
            if (playerData != null) {
                playerData.updateLastSeen();
                plugin.getPlayerDataManager().savePlayerData(playerData);
            }
        });
        
        // Bellekten kaldır
        plugin.getPlayerDataManager().removePlayerData(player.getUniqueId());
    }
    
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (event.getEntity().getKiller() instanceof Player) {
            Player killer = event.getEntity().getKiller();
            plugin.getPlayerDataManager().addKill(killer.getUniqueId());
        }
    }
}