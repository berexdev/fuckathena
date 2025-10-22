package com.bilmem.ranksystem.listeners;

import com.bilmem.ranksystem.RankSystem;
import com.bilmem.ranksystem.models.PlayerData;
import com.bilmem.ranksystem.models.Rank;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

public class PlayerListener implements Listener {
    
    private final RankSystem plugin;
    
    public PlayerListener(RankSystem plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        PlayerData playerData = plugin.getPlayerDataManager().getOrCreatePlayerData(player);
        
        // Oyuncu verilerini güncelle
        playerData.setPlayerName(player.getName());
        playerData.updateLastLogin();
        
        // Rütbe kontrolü yap
        checkAndUpdateRank(playerData);
        
        // Hoş geldin mesajı
        if (!playerData.getCurrentRank().equals("none")) {
            Rank currentRank = plugin.getRankManager().getRank(playerData.getCurrentRank());
            if (currentRank != null) {
                player.sendMessage("§6§lHoş geldin " + currentRank.getDisplayName() + " §6§l" + player.getName() + "!");
            }
        }
    }
    
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        PlayerData playerData = plugin.getPlayerDataManager().getPlayerData(player);
        
        if (playerData != null) {
            // Oyun süresini güncelle (basit hesaplama)
            long sessionTime = System.currentTimeMillis() - playerData.getLastLogin();
            int sessionMinutes = (int) (sessionTime / (1000 * 60));
            playerData.addPlaytime(sessionMinutes);
            
            // Verileri kaydet
            plugin.getPlayerDataManager().savePlayerData(playerData);
        }
    }
    
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        
        if (killer != null && killer != victim) {
            PlayerData killerData = plugin.getPlayerDataManager().getOrCreatePlayerData(killer);
            killerData.addKills(1);
            
            // Rütbe kontrolü yap
            checkAndUpdateRank(killerData);
            
            // Başarı mesajı
            killer.sendMessage("§a+1 öldürme! Toplam: §f" + killerData.getKills());
        }
    }
    
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        
        Player player = (Player) event.getWhoClicked();
        
        // Rütbe menüsü kontrolü
        if (event.getView().getTitle().equals("§6⚔ §eRütbe Sistemi §6⚔")) {
            event.setCancelled(true);
            
            ItemStack clickedItem = event.getCurrentItem();
            if (clickedItem == null || clickedItem.getType() == Material.AIR) return;
            
            // Kapatma butonu
            if (clickedItem.getType() == Material.BARRIER) {
                player.closeInventory();
                return;
            }
            
            // Rütbe item'ları için özel işlemler (gelecekte eklenebilir)
            // Şu an için sadece görüntüleme amaçlı
        }
    }
    
    private void checkAndUpdateRank(PlayerData playerData) {
        Rank currentRank = null;
        if (!playerData.getCurrentRank().equals("none")) {
            currentRank = plugin.getRankManager().getRank(playerData.getCurrentRank());
        }
        
        // En yüksek açılabilir rütbeyi bul
        Rank highestUnlocked = plugin.getRankManager().getHighestUnlockedRank(
            playerData.getKills(), 
            playerData.getMoney(), 
            playerData.getPlaytimeInHours()
        );
        
        if (highestUnlocked != null) {
            // Eğer yeni bir rütbe açıldıysa
            if (currentRank == null || highestUnlocked.getPriority() > currentRank.getPriority()) {
                playerData.setCurrentRank(highestUnlocked.getName());
                
                // Rütbe açılma mesajı
                Player player = plugin.getServer().getPlayer(playerData.getPlayerId());
                if (player != null) {
                    player.sendMessage("§6§l🎉 TEBRİKLER! 🎉");
                    player.sendMessage("§eYeni rütbe kazandınız: " + highestUnlocked.getDisplayName());
                    player.sendMessage("§7Artık daha güçlü bir savaşçısınız!");
                    
                    // Başlık göster
                    player.sendTitle(
                        "§6§l🎉 TEBRİKLER! 🎉",
                        "§e" + highestUnlocked.getDisplayName() + " §erütbesini kazandınız!",
                        10, 70, 20
                    );
                }
            }
        }
    }
}