package com.rankplugin.gui;

import com.rankplugin.RankPlugin;
import com.rankplugin.ranks.RankManager;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RankMenuHandler implements Listener {
    
    private final RankPlugin plugin;
    private final Map<UUID, RankMenu> openMenus;
    
    public RankMenuHandler(RankPlugin plugin) {
        this.plugin = plugin;
        this.openMenus = new HashMap<>();
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }
    
    public void openMenu(Player player) {
        RankMenu menu = new RankMenu(plugin, player);
        openMenus.put(player.getUniqueId(), menu);
        menu.open();
    }
    
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        
        Player player = (Player) event.getWhoClicked();
        RankMenu menu = openMenus.get(player.getUniqueId());
        
        if (menu == null || !event.getInventory().equals(menu.getInventory())) return;
        
        event.setCancelled(true);
        
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;
        
        // Close button
        if (clickedItem.getType() == Material.BARRIER) {
            player.closeInventory();
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.0f);
            return;
        }
        
        // Check if it's a rank item and player can rank up
        if (isRankUpItem(clickedItem) && plugin.getRankManager().canRankUp(plugin.getDataManager().getPlayerData(player.getUniqueId()))) {
            RankManager.RankUpResult result = plugin.getRankManager().rankUp(player);
            
            if (result.isSuccess()) {
                player.sendMessage(result.getMessage());
                player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
                player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 0.8f);
                
                // Show particles
                player.getWorld().spawnParticle(org.bukkit.Particle.TOTEM, player.getLocation().add(0, 1, 0), 50, 0.5, 0.5, 0.5, 0.1);
                
                // Refresh menu
                player.closeInventory();
                plugin.getServer().getScheduler().runTaskLater(plugin, () -> openMenu(player), 5L);
            } else {
                player.sendMessage(result.getMessage());
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            }
        }
    }
    
    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player)) return;
        
        Player player = (Player) event.getPlayer();
        openMenus.remove(player.getUniqueId());
    }
    
    private boolean isRankUpItem(ItemStack item) {
        if (item.getType() != Material.GOLD_INGOT) return false;
        
        if (!item.hasItemMeta() || !item.getItemMeta().hasLore()) return false;
        
        for (String line : item.getItemMeta().getLore()) {
            if (ChatColor.stripColor(line).contains("Rütbe atlamak için tıkla!")) {
                return true;
            }
        }
        
        return false;
    }
}