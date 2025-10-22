package com.server.ranksystem.listeners;

import com.server.ranksystem.RankSystem;
import com.server.ranksystem.data.PlayerData;
import com.server.ranksystem.gui.RankGUI;
import com.server.ranksystem.rank.Rank;
import org.bukkit.ChatColor;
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
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        data.setLastJoin(System.currentTimeMillis());
    }
    
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        data.updatePlaytime();
        plugin.getPlayerDataManager().savePlayer(player.getUniqueId());
    }
    
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer != null && killer instanceof Player) {
            PlayerData data = plugin.getPlayerDataManager().getPlayerData(killer);
            data.addKill();
        }
    }
    
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        
        Player player = (Player) event.getWhoClicked();
        String title = ChatColor.translateAlternateColorCodes('&',
                plugin.getConfig().getString("messages.menu.title", "&d&lRÜTBE SİSTEMİ"));
        
        if (!event.getView().getTitle().equals(title)) return;
        
        event.setCancelled(true);
        
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;
        
        // Sadece altın blok (alınabilir rütbe) tıklanabilir / Only gold blocks (available ranks) are clickable
        if (clickedItem.getType() == Material.GOLD_BLOCK) {
            handleRankClaim(player, clickedItem);
        }
    }
    
    private void handleRankClaim(Player player, ItemStack item) {
        if (!item.hasItemMeta() || !item.getItemMeta().hasDisplayName()) return;
        
        String displayName = item.getItemMeta().getDisplayName();
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        double playerMoney = plugin.getEconomy().getBalance(player);
        
        // Tıklanan rütbeyi bul / Find clicked rank
        for (Rank rank : plugin.getRankManager().getAllRanks()) {
            if (rank.getDisplayName().equals(displayName)) {
                // Zaten sahip mi kontrol et / Check if already owned
                if (data.hasRank(rank.getName())) {
                    String message = plugin.getConfig().getString("messages.prefix", "") +
                                   plugin.getConfig().getString("messages.rank_already_owned", "&cZaten sahipsin!");
                    player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
                    return;
                }
                
                // Gereksinimleri kontrol et / Check requirements
                if (data.getKills() >= rank.getKillsRequired() &&
                    playerMoney >= rank.getMoneyRequired() &&
                    data.getPlaytime() >= rank.getPlaytimeRequired()) {
                    
                    // Parayı çek / Withdraw money
                    plugin.getEconomy().withdrawPlayer(player, rank.getMoneyRequired());
                    
                    // Rütbeyi aç / Unlock rank
                    data.unlockRank(rank.getName());
                    
                    // İzni ver / Grant permission
                    if (!rank.getPermission().isEmpty()) {
                        player.addAttachment(plugin).setPermission(rank.getPermission(), true);
                    }
                    
                    // Veriyi kaydet / Save data
                    plugin.getPlayerDataManager().savePlayer(player.getUniqueId());
                    
                    // Başarı mesajı / Success message
                    String message = plugin.getConfig().getString("messages.prefix", "") +
                                   plugin.getConfig().getString("messages.rank_claimed", "&aRütbe alındı!")
                                           .replace("{rank}", rank.getDisplayName());
                    player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
                    
                    // GUI'yi yenile / Refresh GUI
                    player.closeInventory();
                    new RankGUI(plugin, player).open();
                    
                } else {
                    String message = plugin.getConfig().getString("messages.prefix", "") +
                                   plugin.getConfig().getString("messages.requirements_not_met", "&cGereksinimler karşılanmadı!");
                    player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
                }
                
                return;
            }
        }
    }
}
