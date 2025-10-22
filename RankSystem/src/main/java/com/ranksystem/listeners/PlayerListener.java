package com.ranksystem.listeners;

import com.ranksystem.RankSystemPlugin;
import com.ranksystem.commands.RankCommand;
import com.ranksystem.models.PlayerData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerListener implements Listener {
    
    private final RankSystemPlugin plugin;
    
    public PlayerListener(RankSystemPlugin plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        plugin.getDataManager().onPlayerLogin(event.getPlayer());
    }
    
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        plugin.getDataManager().onPlayerLogout(event.getPlayer());
    }
    
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        
        if (killer != null && killer != event.getEntity()) {
            PlayerData data = plugin.getDataManager().getPlayerData(killer.getUniqueId());
            data.addKill();
            
            // Optional: Send kill message
            killer.sendMessage(plugin.getMessage("prefix") + 
                             "§a+1 Öldürme! §7(Toplam: §e" + data.getKills() + "§7)");
        }
    }
    
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        String title = event.getView().getTitle();
        String menuTitle = plugin.getMessage("menu-title");
        
        if (!title.equals(menuTitle)) {
            return;
        }
        
        event.setCancelled(true);
        
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        
        Player player = (Player) event.getWhoClicked();
        
        if (event.getCurrentItem() == null) {
            return;
        }
        
        RankCommand rankCommand = (RankCommand) plugin.getCommand("rütbe").getExecutor();
        rankCommand.getRankMenu().handleClick(player, event.getCurrentItem());
    }
}
