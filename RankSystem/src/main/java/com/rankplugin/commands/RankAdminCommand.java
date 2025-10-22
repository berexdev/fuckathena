package com.rankplugin.commands;

import com.rankplugin.RankPlugin;
import com.rankplugin.data.PlayerData;
import com.rankplugin.ranks.Rank;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class RankAdminCommand implements CommandExecutor, TabCompleter {
    
    private final RankPlugin plugin;
    
    public RankAdminCommand(RankPlugin plugin) {
        this.plugin = plugin;
        plugin.getCommand("rutbeadmin").setTabCompleter(this);
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("ranksystem.admin")) {
            sender.sendMessage(ChatColor.RED + "Bu komutu kullanmak için yetkiniz yok!");
            return true;
        }
        
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }
        
        switch (args[0].toLowerCase()) {
            case "set":
                if (args.length < 3) {
                    sender.sendMessage(ChatColor.RED + "Kullanım: /rutbeadmin set <oyuncu> <rütbe>");
                    return true;
                }
                setRank(sender, args[1], args[2]);
                break;
                
            case "addkills":
                if (args.length < 3) {
                    sender.sendMessage(ChatColor.RED + "Kullanım: /rutbeadmin addkills <oyuncu> <miktar>");
                    return true;
                }
                addKills(sender, args[1], args[2]);
                break;
                
            case "setmoney":
                if (args.length < 3) {
                    sender.sendMessage(ChatColor.RED + "Kullanım: /rutbeadmin setmoney <oyuncu> <miktar>");
                    return true;
                }
                setMoney(sender, args[1], args[2]);
                break;
                
            case "setplaytime":
                if (args.length < 3) {
                    sender.sendMessage(ChatColor.RED + "Kullanım: /rutbeadmin setplaytime <oyuncu> <saat>");
                    return true;
                }
                setPlaytime(sender, args[1], args[2]);
                break;
                
            case "info":
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Kullanım: /rutbeadmin info <oyuncu>");
                    return true;
                }
                showInfo(sender, args[1]);
                break;
                
            case "reload":
                plugin.getConfigManager().reload();
                sender.sendMessage(ChatColor.GREEN + "Konfigurasyon başarıyla yenilendi!");
                break;
                
            default:
                sendHelp(sender);
                break;
        }
        
        return true;
    }
    
    private void sendHelp(CommandSender sender) {
        sender.sendMessage(ChatColor.GOLD + "========== " + ChatColor.YELLOW + "Rütbe Admin Komutları" + ChatColor.GOLD + " ==========");
        sender.sendMessage(ChatColor.YELLOW + "/rutbeadmin set <oyuncu> <rütbe>" + ChatColor.GRAY + " - Oyuncunun rütbesini ayarla");
        sender.sendMessage(ChatColor.YELLOW + "/rutbeadmin addkills <oyuncu> <miktar>" + ChatColor.GRAY + " - Oyuncuya öldürme ekle");
        sender.sendMessage(ChatColor.YELLOW + "/rutbeadmin setmoney <oyuncu> <miktar>" + ChatColor.GRAY + " - Oyuncunun parasını ayarla");
        sender.sendMessage(ChatColor.YELLOW + "/rutbeadmin setplaytime <oyuncu> <saat>" + ChatColor.GRAY + " - Oyuncunun oyun süresini ayarla");
        sender.sendMessage(ChatColor.YELLOW + "/rutbeadmin info <oyuncu>" + ChatColor.GRAY + " - Oyuncu bilgilerini göster");
        sender.sendMessage(ChatColor.YELLOW + "/rutbeadmin reload" + ChatColor.GRAY + " - Konfigurasyonu yenile");
    }
    
    private void setRank(CommandSender sender, String playerName, String rankId) {
        Player target = Bukkit.getPlayer(playerName);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Oyuncu bulunamadı!");
            return;
        }
        
        PlayerData playerData = plugin.getDataManager().getPlayerData(target.getUniqueId());
        if (playerData == null) {
            sender.sendMessage(ChatColor.RED + "Oyuncu verileri bulunamadı!");
            return;
        }
        
        Rank rank = plugin.getRankManager().getRank(rankId.toLowerCase());
        if (rank == null) {
            sender.sendMessage(ChatColor.RED + "Geçersiz rütbe! Mevcut rütbeler: " + 
                    plugin.getRankManager().getAllRanks().stream()
                            .map(Rank::getId)
                            .collect(Collectors.joining(", ")));
            return;
        }
        
        playerData.setCurrentRank(rankId.toLowerCase());
        plugin.getDataManager().savePlayerData(playerData);
        
        sender.sendMessage(ChatColor.GREEN + target.getName() + " adlı oyuncunun rütbesi " + 
                rank.getName() + ChatColor.GREEN + " olarak ayarlandı!");
        target.sendMessage(ChatColor.GREEN + "Rütbeniz " + rank.getName() + ChatColor.GREEN + " olarak güncellendi!");
    }
    
    private void addKills(CommandSender sender, String playerName, String amount) {
        Player target = Bukkit.getPlayer(playerName);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Oyuncu bulunamadı!");
            return;
        }
        
        PlayerData playerData = plugin.getDataManager().getPlayerData(target.getUniqueId());
        if (playerData == null) {
            sender.sendMessage(ChatColor.RED + "Oyuncu verileri bulunamadı!");
            return;
        }
        
        try {
            int kills = Integer.parseInt(amount);
            playerData.setKills(playerData.getKills() + kills);
            plugin.getDataManager().savePlayerData(playerData);
            
            sender.sendMessage(ChatColor.GREEN + target.getName() + " adlı oyuncuya " + kills + " öldürme eklendi!");
            sender.sendMessage(ChatColor.GRAY + "Yeni öldürme sayısı: " + playerData.getKills());
        } catch (NumberFormatException e) {
            sender.sendMessage(ChatColor.RED + "Geçersiz sayı!");
        }
    }
    
    private void setMoney(CommandSender sender, String playerName, String amount) {
        Player target = Bukkit.getPlayer(playerName);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Oyuncu bulunamadı!");
            return;
        }
        
        PlayerData playerData = plugin.getDataManager().getPlayerData(target.getUniqueId());
        if (playerData == null) {
            sender.sendMessage(ChatColor.RED + "Oyuncu verileri bulunamadı!");
            return;
        }
        
        try {
            double money = Double.parseDouble(amount);
            playerData.setMoney(money);
            plugin.getDataManager().savePlayerData(playerData);
            
            sender.sendMessage(ChatColor.GREEN + target.getName() + " adlı oyuncunun parası " + 
                    String.format("%.2f", money) + " olarak ayarlandı!");
        } catch (NumberFormatException e) {
            sender.sendMessage(ChatColor.RED + "Geçersiz sayı!");
        }
    }
    
    private void setPlaytime(CommandSender sender, String playerName, String hours) {
        Player target = Bukkit.getPlayer(playerName);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Oyuncu bulunamadı!");
            return;
        }
        
        PlayerData playerData = plugin.getDataManager().getPlayerData(target.getUniqueId());
        if (playerData == null) {
            sender.sendMessage(ChatColor.RED + "Oyuncu verileri bulunamadı!");
            return;
        }
        
        try {
            long hoursValue = Long.parseLong(hours);
            playerData.setPlaytime(hoursValue * 3600); // Convert hours to seconds
            plugin.getDataManager().savePlayerData(playerData);
            
            sender.sendMessage(ChatColor.GREEN + target.getName() + " adlı oyuncunun oyun süresi " + 
                    hoursValue + " saat olarak ayarlandı!");
        } catch (NumberFormatException e) {
            sender.sendMessage(ChatColor.RED + "Geçersiz sayı!");
        }
    }
    
    private void showInfo(CommandSender sender, String playerName) {
        Player target = Bukkit.getPlayer(playerName);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Oyuncu bulunamadı!");
            return;
        }
        
        PlayerData playerData = plugin.getDataManager().getPlayerData(target.getUniqueId());
        if (playerData == null) {
            sender.sendMessage(ChatColor.RED + "Oyuncu verileri bulunamadı!");
            return;
        }
        
        Rank currentRank = plugin.getRankManager().getPlayerRank(playerData);
        
        sender.sendMessage(ChatColor.GOLD + "========== " + ChatColor.YELLOW + target.getName() + " Bilgileri" + ChatColor.GOLD + " ==========");
        sender.sendMessage(ChatColor.YELLOW + "Rütbe: " + currentRank.getName());
        sender.sendMessage(ChatColor.YELLOW + "Öldürme: " + ChatColor.WHITE + playerData.getKills());
        sender.sendMessage(ChatColor.YELLOW + "Para: " + ChatColor.WHITE + String.format("%.2f", playerData.getMoney()));
        sender.sendMessage(ChatColor.YELLOW + "Oyun Süresi: " + ChatColor.WHITE + playerData.getPlaytimeHours() + " saat");
    }
    
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("ranksystem.admin")) {
            return new ArrayList<>();
        }
        
        if (args.length == 1) {
            return Arrays.asList("set", "addkills", "setmoney", "setplaytime", "info", "reload")
                    .stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }
        
        if (args.length == 2 && !args[0].equalsIgnoreCase("reload")) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(s -> s.toLowerCase().startsWith(args[1].toLowerCase()))
                    .collect(Collectors.toList());
        }
        
        if (args.length == 3 && args[0].equalsIgnoreCase("set")) {
            return plugin.getRankManager().getAllRanks().stream()
                    .map(Rank::getId)
                    .filter(s -> s.startsWith(args[2].toLowerCase()))
                    .collect(Collectors.toList());
        }
        
        return new ArrayList<>();
    }
}