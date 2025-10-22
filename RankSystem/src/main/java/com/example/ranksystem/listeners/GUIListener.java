package com.example.ranksystem.listeners;

import com.example.ranksystem.RankSystemPlugin;
import com.example.ranksystem.gui.RankGUI;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

public class GUIListener implements Listener {
    private final RankSystemPlugin plugin;
    private final RankGUI rankGUI;
    
    public GUIListener(RankSystemPlugin plugin) {
        this.plugin = plugin;
        this.rankGUI = new RankGUI(plugin);
    }
    
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        
        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getTitle();
        String configTitle = colorize(plugin.getConfig().getString("gui.title", ""));
        
        if (!title.equals(configTitle)) return;
        
        event.setCancelled(true);
        
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;
        
        String itemName = clickedItem.getItemMeta() != null ? 
            clickedItem.getItemMeta().getDisplayName() : "";
        
        // Yenile butonu
        if (itemName.contains("Yenile")) {
            // Rütbe yükseltme kontrolü
            boolean upgraded = plugin.getRankManager().checkAndUpgradeRank(player);
            
            if (!upgraded) {
                String message = plugin.getConfig().getString("messages.requirements-not-met", "");
                player.sendMessage(colorize(plugin.getConfig().getString("messages.prefix", "") + message));
            }
            
            // Menüyü yenile
            player.closeInventory();
            rankGUI.openRankMenu(player);
            return;
        }
        
        // Kapat butonu
        if (itemName.contains("Kapat")) {
            player.closeInventory();
            return;
        }
        
        // Rütbe kartlarına tıklama
        if (clickedItem.getType() == Material.IRON_SWORD || 
            clickedItem.getType() == Material.GOLDEN_SWORD || 
            clickedItem.getType() == Material.DIAMOND_SWORD || 
            clickedItem.getType() == Material.NETHERITE_SWORD) {
            
            // Rütbe yükseltme kontrolü
            boolean upgraded = plugin.getRankManager().checkAndUpgradeRank(player);
            
            if (upgraded) {
                // Menüyü yenile
                player.closeInventory();
                rankGUI.openRankMenu(player);
            } else {
                String message = plugin.getConfig().getString("messages.requirements-not-met", "");
                player.sendMessage(colorize(plugin.getConfig().getString("messages.prefix", "") + message));
            }
        }
    }
    
    private String colorize(String text) {
        return text.replace("&", "§");
    }
}