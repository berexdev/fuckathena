package com.example.ranksystem.listeners;

import com.example.ranksystem.RankSystemPlugin;
import com.example.ranksystem.models.PlayerData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerListener implements Listener {
    private final RankSystemPlugin plugin;
    
    public PlayerListener(RankSystemPlugin plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        PlayerData playerData = plugin.getDataManager().getPlayerData(player.getUniqueId());
        playerData.startSession(); // Oturum başlat
    }
    
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        PlayerData playerData = plugin.getDataManager().getPlayerData(player.getUniqueId());
        playerData.updatePlaytime(); // Oyun süresini güncelle
        plugin.getDataManager().savePlayerData(player.getUniqueId()); // Verileri kaydet
    }
    
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        
        if (killer != null && killer != victim) {
            // Katil oyuncuya öldürme ekle
            PlayerData killerData = plugin.getDataManager().getPlayerData(killer.getUniqueId());
            killerData.addKill();
            
            // Rütbe yükseltme kontrolü
            plugin.getRankManager().checkAndUpgradeRank(killer);
            
            // Verileri kaydet
            plugin.getDataManager().savePlayerData(killer.getUniqueId());
        }
    }
}