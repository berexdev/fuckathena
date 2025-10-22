package com.example.ranksystem.commands;

import com.example.ranksystem.RankSystem;
import com.example.ranksystem.gui.RankMenu;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class RankCommand implements CommandExecutor {
    
    private final RankSystem plugin;
    private final RankMenu rankMenu;
    
    public RankCommand(RankSystem plugin) {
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
        
        if (args.length == 0) {
            // Rütbe menüsünü aç
            rankMenu.openRankMenu(player);
            return true;
        }
        
        if (args[0].equalsIgnoreCase("info")) {
            showRankInfo(player);
            return true;
        }
        
        if (args[0].equalsIgnoreCase("help")) {
            showHelp(player);
            return true;
        }
        
        if (args[0].equalsIgnoreCase("reload") && player.hasPermission("ranksystem.admin")) {
            plugin.reloadConfig();
            player.sendMessage("§a§lRankSystem config dosyası yeniden yüklendi!");
            return true;
        }
        
        player.sendMessage("§cBilinmeyen komut! /rutbe yazarak menüyü açabilirsiniz.");
        return true;
    }
    
    private void showRankInfo(Player player) {
        var data = plugin.getPlayerDataManager().getOrCreatePlayerData(player);
        
        player.sendMessage("§6§l=== RÜTBE BİLGİLERİNİZ ===");
        player.sendMessage("§7Mevcut Rütbe: " + data.getCurrentRank().getColoredName());
        player.sendMessage("§7Öldürme: §c" + data.getKills());
        player.sendMessage("§7Para: §6" + data.getMoney() + "₺");
        player.sendMessage("§7Oyun Süresi: §b" + data.getPlaytimeInHours() + " saat");
        
        if (data.getNextAvailableRank() != null) {
            var nextRank = data.getNextAvailableRank();
            player.sendMessage("");
            player.sendMessage("§a§lSonraki Rütbe: " + nextRank.getColoredName());
            player.sendMessage("§7Gerekli Öldürme: §c" + nextRank.getRequiredKills());
            player.sendMessage("§7Gerekli Para: §6" + nextRank.getRequiredMoney() + "₺");
            player.sendMessage("§7Gerekli Oyun Süresi: §b" + nextRank.getRequiredPlaytime() + " saat");
        } else {
            player.sendMessage("");
            player.sendMessage("§e§lTebrikler! En yüksek rütbeye sahipsiniz!");
        }
    }
    
    private void showHelp(Player player) {
        player.sendMessage("§6§l=== RÜTBE SİSTEMİ YARDIM ===");
        player.sendMessage("§7/rutbe §8- Rütbe menüsünü açar");
        player.sendMessage("§7/rutbe info §8- Rütbe bilgilerinizi gösterir");
        player.sendMessage("§7/rutbe help §8- Bu yardım menüsünü gösterir");
        
        if (player.hasPermission("ranksystem.admin")) {
            player.sendMessage("§7/rutbe reload §8- Config dosyasını yeniden yükler");
        }
    }
}