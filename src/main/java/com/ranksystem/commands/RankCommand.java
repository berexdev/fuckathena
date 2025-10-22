package com.ranksystem.commands;

import com.ranksystem.RankSystem;
import com.ranksystem.gui.RankMenu;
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
            sender.sendMessage("§cBu komut sadece oyuncular tarafından kullanılabilir!");
            return true;
        }
        
        Player player = (Player) sender;
        
        if (args.length == 0) {
            // Rütbe menüsünü aç
            new RankMenu(plugin, player).openMenu();
            return true;
        }
        
        if (args.length == 1 && args[0].equalsIgnoreCase("yardım")) {
            player.sendMessage("§6§l=== RÜTBE SİSTEMİ YARDIM ===");
            player.sendMessage("§e/rutbe §7- Rütbe menüsünü açar");
            player.sendMessage("§e/rutbe yardım §7- Bu yardım menüsünü gösterir");
            return true;
        }
        
        player.sendMessage("§cGeçersiz komut! §e/rutbe yardım §cyazın.");
        return true;
    }
}