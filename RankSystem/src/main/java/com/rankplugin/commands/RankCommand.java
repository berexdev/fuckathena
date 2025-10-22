package com.rankplugin.commands;

import com.rankplugin.RankPlugin;
import com.rankplugin.gui.RankMenuHandler;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class RankCommand implements CommandExecutor {
    
    private final RankPlugin plugin;
    private final RankMenuHandler menuHandler;
    
    public RankCommand(RankPlugin plugin) {
        this.plugin = plugin;
        this.menuHandler = new RankMenuHandler(plugin);
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Bu komut sadece oyuncular tarafından kullanılabilir!");
            return true;
        }
        
        Player player = (Player) sender;
        
        if (plugin.getDataManager().getPlayerData(player.getUniqueId()) == null) {
            player.sendMessage("§cVerileriniz yükleniyor, lütfen tekrar deneyin!");
            return true;
        }
        
        menuHandler.openMenu(player);
        return true;
    }
}