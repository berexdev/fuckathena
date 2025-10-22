package com.ranksystem.commands;

import com.ranksystem.RankSystemPlugin;
import com.ranksystem.gui.RankMenu;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class RankCommand implements CommandExecutor {
    
    private final RankSystemPlugin plugin;
    private final RankMenu rankMenu;
    
    public RankCommand(RankSystemPlugin plugin) {
        this.plugin = plugin;
        this.rankMenu = new RankMenu(plugin);
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cBu komut sadece oyuncular tarafından kullanılabilir!");
            return true;
        }
        
        Player player = (Player) sender;
        rankMenu.openMenu(player);
        
        return true;
    }
    
    public RankMenu getRankMenu() {
        return rankMenu;
    }
}
