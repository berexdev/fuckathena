package com.rankSystem.commands;

import com.rankSystem.RankSystemPlugin;
import com.rankSystem.gui.RankGUI;
import com.rankSystem.models.PlayerData;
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
            sender.sendMessage("§cBu komutu sadece oyuncular kullanabilir!");
            return true;
        }
        
        Player player = (Player) sender;
        
        if (!player.hasPermission("ranksystem.use")) {
            player.sendMessage("§cBu komutu kullanmak için yetkiniz yok!");
            return true;
        }
        
        if (args.length == 0) {
            // Open GUI
            rankGUI.openRankMenu(player);
            return true;
        }
        
        // Admin commands
        if (args.length >= 2 && player.hasPermission("ranksystem.admin")) {
            String subCommand = args[0].toLowerCase();
            
            switch (subCommand) {
                case "setkills":
                case "öldürmeayarla":
                    handleSetKills(player, args);
                    break;
                case "addkills":
                case "öldürmeekle":
                    handleAddKills(player, args);
                    break;
                case "setplaytime":
                case "süreayarla":
                    handleSetPlaytime(player, args);
                    break;
                case "info":
                case "bilgi":
                    handleInfo(player, args);
                    break;
                default:
                    sendHelpMessage(player);
                    break;
            }
            return true;
        }
        
        // Invalid usage
        rankGUI.openRankMenu(player);
        return true;
    }
    
    private void handleSetKills(Player sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("§cKullanım: /rütbe setkills <oyuncu> <miktar>");
            return;
        }
        
        Player target = plugin.getServer().getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage("§cOyuncu bulunamadı!");
            return;
        }
        
        try {
            int kills = Integer.parseInt(args[2]);
            PlayerData data = plugin.getDataManager().getPlayerData(target.getUniqueId());
            data.setKills(kills);
            plugin.getDataManager().savePlayerData(data);
            
            sender.sendMessage(String.format("§a%s oyuncusunun öldürme sayısı %d olarak ayarlandı!", target.getName(), kills));
        } catch (NumberFormatException e) {
            sender.sendMessage("§cGeçerli bir sayı girin!");
        }
    }
    
    private void handleAddKills(Player sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("§cKullanım: /rütbe addkills <oyuncu> <miktar>");
            return;
        }
        
        Player target = plugin.getServer().getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage("§cOyuncu bulunamadı!");
            return;
        }
        
        try {
            int kills = Integer.parseInt(args[2]);
            PlayerData data = plugin.getDataManager().getPlayerData(target.getUniqueId());
            data.setKills(data.getKills() + kills);
            plugin.getDataManager().savePlayerData(data);
            
            sender.sendMessage(String.format("§a%s oyuncusuna %d öldürme eklendi! Toplam: %d", 
                             target.getName(), kills, data.getKills()));
        } catch (NumberFormatException e) {
            sender.sendMessage("§cGeçerli bir sayı girin!");
        }
    }
    
    private void handleSetPlaytime(Player sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("§cKullanım: /rütbe setplaytime <oyuncu> <saat>");
            return;
        }
        
        Player target = plugin.getServer().getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage("§cOyuncu bulunamadı!");
            return;
        }
        
        try {
            int hours = Integer.parseInt(args[2]);
            PlayerData data = plugin.getDataManager().getPlayerData(target.getUniqueId());
            data.setPlaytimeSeconds(hours * 3600L);
            plugin.getDataManager().savePlayerData(data);
            
            sender.sendMessage(String.format("§a%s oyuncusunun oyun süresi %d saat olarak ayarlandı!", target.getName(), hours));
        } catch (NumberFormatException e) {
            sender.sendMessage("§cGeçerli bir sayı girin!");
        }
    }
    
    private void handleInfo(Player sender, String[] args) {
        Player target = args.length >= 2 ? plugin.getServer().getPlayer(args[1]) : sender;
        
        if (target == null) {
            sender.sendMessage("§cOyuncu bulunamadı!");
            return;
        }
        
        PlayerData data = plugin.getDataManager().getPlayerData(target.getUniqueId());
        double balance = plugin.getEconomy().getBalance(target);
        
        sender.sendMessage("§6§l▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
        sender.sendMessage("§f");
        sender.sendMessage("§6§l                 " + target.getName() + " - Rütbe Bilgileri");
        sender.sendMessage("§f");
        sender.sendMessage("§7Mevcut Rütbe: " + (data.getCurrentRank() != null ? data.getCurrentRank().getDisplayName() : "§cYok"));
        sender.sendMessage("§c⚔ Öldürme: §f" + data.getKills());
        sender.sendMessage("§a$ Para: §f" + String.format("%.0f", balance));
        sender.sendMessage("§b⏰ Oyun Süresi: §f" + data.getFormattedPlaytime());
        sender.sendMessage("§f");
        sender.sendMessage("§6§l▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
    }
    
    private void sendHelpMessage(Player player) {
        player.sendMessage("§6§l▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
        player.sendMessage("§f");
        player.sendMessage("§6§l                    Rütbe Sistemi Komutları");
        player.sendMessage("§f");
        player.sendMessage("§e/rütbe §7- Rütbe menüsünü açar");
        player.sendMessage("§e/rütbe info [oyuncu] §7- Oyuncu bilgilerini gösterir");
        if (player.hasPermission("ranksystem.admin")) {
            player.sendMessage("§f");
            player.sendMessage("§c§lAdmin Komutları:");
            player.sendMessage("§c/rütbe setkills <oyuncu> <miktar> §7- Öldürme sayısını ayarlar");
            player.sendMessage("§c/rütbe addkills <oyuncu> <miktar> §7- Öldürme sayısını ekler");
            player.sendMessage("§c/rütbe setplaytime <oyuncu> <saat> §7- Oyun süresini ayarlar");
        }
        player.sendMessage("§f");
        player.sendMessage("§6§l▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
    }
}