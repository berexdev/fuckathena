package com.example.ranksystem.commands;

import com.example.ranksystem.RankSystemPlugin;
import com.example.ranksystem.gui.RankGUI;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class RankCommand implements CommandExecutor {
    private final RankSystemPlugin plugin;
    private final RankGUI rankGUI;
    
    public RankCommand(RankSystemPlugin plugin) {
        this.plugin = plugin;
        this.rankGUI = new RankGUI(plugin);
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Bu komut sadece oyuncular tarafından kullanılabilir!");
            return true;
        }
        
        Player player = (Player) sender;
        
        if (!player.hasPermission("ranksystem.use")) {
            String message = plugin.getConfig().getString("messages.no-permission", "");
            player.sendMessage(colorize(plugin.getConfig().getString("messages.prefix", "") + message));
            return true;
        }
        
        if (args.length == 0) {
            // Rütbe menüsünü aç
            rankGUI.openRankMenu(player);
            return true;
        }
        
        // Admin komutları
        if (args.length > 0 && player.hasPermission("ranksystem.admin")) {
            handleAdminCommands(player, args);
            return true;
        }
        
        return false;
    }
    
    private void handleAdminCommands(Player player, String[] args) {
        String subCommand = args[0].toLowerCase();
        
        switch (subCommand) {
            case "reload":
                plugin.reloadConfig();
                player.sendMessage(colorize(plugin.getConfig().getString("messages.prefix", "") + "&aKonfigürasyon yeniden yüklendi!"));
                break;
                
            case "reset":
                if (args.length < 2) {
                    player.sendMessage(colorize(plugin.getConfig().getString("messages.prefix", "") + "&cKullanım: /rütbe reset <oyuncu>"));
                    return;
                }
                
                Player target = plugin.getServer().getPlayer(args[1]);
                if (target == null) {
                    player.sendMessage(colorize(plugin.getConfig().getString("messages.prefix", "") + "&cOyuncu bulunamadı!"));
                    return;
                }
                
                // Oyuncu verilerini sıfırla
                plugin.getDataManager().getPlayerData(target.getUniqueId()).setCurrentRank("Yok");
                plugin.getDataManager().getPlayerData(target.getUniqueId()).setKills(0);
                plugin.getDataManager().getPlayerData(target.getUniqueId()).setTotalPlaytime(0);
                plugin.getDataManager().savePlayerData(target.getUniqueId());
                
                player.sendMessage(colorize(plugin.getConfig().getString("messages.prefix", "") + "&a" + target.getName() + " oyuncusunun verileri sıfırlandı!"));
                break;
                
            case "addkill":
                if (args.length < 3) {
                    player.sendMessage(colorize(plugin.getConfig().getString("messages.prefix", "") + "&cKullanım: /rütbe addkill <oyuncu> <miktar>"));
                    return;
                }
                
                Player killTarget = plugin.getServer().getPlayer(args[1]);
                if (killTarget == null) {
                    player.sendMessage(colorize(plugin.getConfig().getString("messages.prefix", "") + "&cOyuncu bulunamadı!"));
                    return;
                }
                
                try {
                    int kills = Integer.parseInt(args[2]);
                    int currentKills = plugin.getDataManager().getPlayerData(killTarget.getUniqueId()).getKills();
                    plugin.getDataManager().getPlayerData(killTarget.getUniqueId()).setKills(currentKills + kills);
                    plugin.getDataManager().savePlayerData(killTarget.getUniqueId());
                    
                    player.sendMessage(colorize(plugin.getConfig().getString("messages.prefix", "") + 
                        "&a" + killTarget.getName() + " oyuncusuna " + kills + " öldürme eklendi!"));
                } catch (NumberFormatException e) {
                    player.sendMessage(colorize(plugin.getConfig().getString("messages.prefix", "") + "&cGeçersiz sayı!"));
                }
                break;
                
            default:
                player.sendMessage(colorize(plugin.getConfig().getString("messages.prefix", "") + "&cGeçersiz komut!"));
                player.sendMessage(colorize("&7Kullanılabilir komutlar:"));
                player.sendMessage(colorize("&7- /rütbe reload"));
                player.sendMessage(colorize("&7- /rütbe reset <oyuncu>"));
                player.sendMessage(colorize("&7- /rütbe addkill <oyuncu> <miktar>"));
                break;
        }
    }
    
    private String colorize(String text) {
        return text.replace("&", "§");
    }
}