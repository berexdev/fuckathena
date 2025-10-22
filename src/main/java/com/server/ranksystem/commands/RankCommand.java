package com.server.ranksystem.commands;

import com.server.ranksystem.RankSystem;
import com.server.ranksystem.gui.RankGUI;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class RankCommand implements CommandExecutor {
    
    private final RankSystem plugin;
    
    public RankCommand(RankSystem plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Bu komut sadece oyuncular tarafından kullanılabilir!");
            return true;
        }
        
        Player player = (Player) sender;
        
        if (!player.hasPermission("ranksystem.use")) {
            String message = plugin.getConfig().getString("messages.prefix", "") +
                           plugin.getConfig().getString("messages.no_permission", "&cYetkiniz yok!");
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            return true;
        }
        
        // Oyuncu süresini güncelle / Update playtime
        plugin.getPlayerDataManager().getPlayerData(player).updatePlaytime();
        
        // GUI'yi aç / Open GUI
        RankGUI gui = new RankGUI(plugin, player);
        gui.open();
        
        return true;
    }
}
