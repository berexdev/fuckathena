package com.bilmem.ranksystem.commands;

import com.bilmem.ranksystem.RankSystem;
import com.bilmem.ranksystem.menus.RankMenu;
import com.bilmem.ranksystem.models.PlayerData;
import com.bilmem.ranksystem.models.Rank;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RankCommand implements CommandExecutor, TabCompleter {
    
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
        
        if (!player.hasPermission("ranksystem.use")) {
            player.sendMessage("§cBu komutu kullanma izniniz yok!");
            return true;
        }
        
        if (args.length == 0) {
            // Rütbe menüsünü aç
            RankMenu menu = new RankMenu(plugin, player);
            menu.open();
            return true;
        }
        
        String subCommand = args[0].toLowerCase();
        
        switch (subCommand) {
            case "reload":
                if (!player.hasPermission("ranksystem.admin")) {
                    player.sendMessage("§cBu komutu kullanma izniniz yok!");
                    return true;
                }
                plugin.reloadConfig();
                player.sendMessage("§aKonfigürasyon yeniden yüklendi!");
                break;
                
            case "info":
                showPlayerInfo(player);
                break;
                
            case "help":
                showHelp(player);
                break;
                
            default:
                player.sendMessage("§cBilinmeyen alt komut! /rutbe help yazarak yardım alabilirsiniz.");
                break;
        }
        
        return true;
    }
    
    private void showPlayerInfo(Player player) {
        PlayerData playerData = plugin.getPlayerDataManager().getOrCreatePlayerData(player);
        
        player.sendMessage("§6§l=== RÜTBE BİLGİLERİ ===");
        player.sendMessage("§7Oyuncu: §f" + player.getName());
        player.sendMessage("§7Mevcut Rütbe: " + getCurrentRankDisplay(playerData));
        player.sendMessage("§7Öldürme: §f" + playerData.getKills());
        player.sendMessage("§7Para: §f" + playerData.getMoney());
        player.sendMessage("§7Oyun Süresi: §f" + playerData.getFormattedPlaytime());
        player.sendMessage("§6§l=====================");
    }
    
    private String getCurrentRankDisplay(PlayerData playerData) {
        if (playerData.getCurrentRank().equals("none")) {
            return "§7Rütbesiz";
        }
        
        Rank currentRank = plugin.getRankManager().getRank(playerData.getCurrentRank());
        if (currentRank != null) {
            return currentRank.getDisplayName();
        }
        
        return "§7Bilinmeyen";
    }
    
    private void showHelp(Player player) {
        player.sendMessage("§6§l=== RÜTBE KOMUTLARI ===");
        player.sendMessage("§e/rutbe §7- Rütbe menüsünü açar");
        player.sendMessage("§e/rutbe info §7- Rütbe bilgilerinizi gösterir");
        player.sendMessage("§e/rutbe help §7- Bu yardım menüsünü gösterir");
        
        if (player.hasPermission("ranksystem.admin")) {
            player.sendMessage("§e/rutbe reload §7- Konfigürasyonu yeniden yükler");
        }
        
        player.sendMessage("§6§l=====================");
    }
    
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        
        if (args.length == 1) {
            List<String> subCommands = Arrays.asList("info", "help");
            
            if (sender.hasPermission("ranksystem.admin")) {
                subCommands = new ArrayList<>(subCommands);
                subCommands.add("reload");
            }
            
            for (String subCommand : subCommands) {
                if (subCommand.toLowerCase().startsWith(args[0].toLowerCase())) {
                    completions.add(subCommand);
                }
            }
        }
        
        return completions;
    }
}