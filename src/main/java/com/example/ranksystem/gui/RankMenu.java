package com.example.ranksystem.gui;

import com.example.ranksystem.Rank;
import com.example.ranksystem.RankSystem;
import com.example.ranksystem.data.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RankMenu {
    
    private final RankSystem plugin;
    
    public RankMenu(RankSystem plugin) {
        this.plugin = plugin;
    }
    
    public void openRankMenu(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getOrCreatePlayerData(player);
        
        Inventory inv = Bukkit.createInventory(null, 54, "§6§lRütbe Sistemi");
        
        // Dekoratif camlar
        fillGlass(inv);
        
        // Oyuncu bilgileri
        createPlayerInfo(inv, data);
        
        // Rütbe bilgileri
        createRankInfo(inv, data);
        
        // Dekoratif öğeler
        createDecorations(inv);
        
        player.openInventory(inv);
    }
    
    private void fillGlass(Inventory inv) {
        ItemStack glass = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta glassMeta = glass.getItemMeta();
        glassMeta.setDisplayName(" ");
        glass.setItemMeta(glassMeta);
        
        for (int i = 0; i < 54; i++) {
            if (inv.getItem(i) == null) {
                inv.setItem(i, glass);
            }
        }
    }
    
    private void createPlayerInfo(Inventory inv, PlayerData data) {
        // Oyuncu kafası ve bilgileri
        ItemStack playerHead = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta headMeta = playerHead.getItemMeta();
        headMeta.setDisplayName("§e§l" + data.getPlayerName());
        
        List<String> lore = new ArrayList<>();
        lore.add("§7Mevcut Rütbe: " + data.getCurrentRank().getColoredName());
        lore.add("§7Öldürme: §c" + data.getKills());
        lore.add("§7Para: §6" + data.getMoney() + "₺");
        lore.add("§7Oyun Süresi: §b" + data.getPlaytimeInHours() + " saat");
        
        headMeta.setLore(lore);
        playerHead.setItemMeta(headMeta);
        inv.setItem(4, playerHead);
        
        // İstatistikler
        ItemStack stats = new ItemStack(Material.BOOK);
        ItemMeta statsMeta = stats.getItemMeta();
        statsMeta.setDisplayName("§a§lİstatistikleriniz");
        
        List<String> statsLore = new ArrayList<>();
        statsLore.add("§7Toplam Öldürme: §c" + data.getKills());
        statsLore.add("§7Toplam Para: §6" + data.getMoney() + "₺");
        statsLore.add("§7Toplam Oyun Süresi: §b" + data.getPlaytimeInHours() + " saat");
        statsLore.add("");
        statsLore.add("§7Mevcut Rütbe: " + data.getCurrentRank().getColoredName());
        
        statsMeta.setLore(statsLore);
        stats.setItemMeta(statsMeta);
        inv.setItem(13, stats);
    }
    
    private void createRankInfo(Inventory inv, PlayerData data) {
        int slot = 20;
        
        for (Rank rank : Rank.values()) {
            if (rank == Rank.NONE) continue;
            
            ItemStack rankItem = new ItemStack(rank.getIcon());
            ItemMeta meta = rankItem.getItemMeta();
            meta.setDisplayName(rank.getColoredName());
            
            List<String> lore = new ArrayList<>();
            lore.add("§7Gerekli Öldürme: §c" + rank.getRequiredKills());
            lore.add("§7Gerekli Para: §6" + rank.getRequiredMoney() + "₺");
            lore.add("§7Gerekli Oyun Süresi: §b" + rank.getRequiredPlaytime() + " saat");
            lore.add("");
            
            // İlerleme durumu
            boolean hasKills = data.getKills() >= rank.getRequiredKills();
            boolean hasMoney = data.getMoney() >= rank.getRequiredMoney();
            boolean hasPlaytime = data.getPlaytimeInHours() >= rank.getRequiredPlaytime();
            
            if (rank.getPriority() <= data.getCurrentRank().getPriority()) {
                lore.add("§a§l✓ Bu rütbeye sahipsiniz!");
            } else if (hasKills && hasMoney && hasPlaytime) {
                lore.add("§e§l⚡ Bu rütbeye yükselmeye hazırsınız!");
            } else {
                lore.add("§c§l✗ Gereksinimler:");
                if (!hasKills) {
                    lore.add("§c  • Öldürme: " + data.getKills() + "/" + rank.getRequiredKills());
                }
                if (!hasMoney) {
                    lore.add("§c  • Para: " + data.getMoney() + "/" + rank.getRequiredMoney());
                }
                if (!hasPlaytime) {
                    lore.add("§c  • Oyun Süresi: " + data.getPlaytimeInHours() + "/" + rank.getRequiredPlaytime());
                }
            }
            
            meta.setLore(lore);
            rankItem.setItemMeta(meta);
            
            inv.setItem(slot, rankItem);
            slot += 2;
        }
    }
    
    private void createDecorations(Inventory inv) {
        // Sol üst köşe
        ItemStack leftTop = new ItemStack(Material.NETHER_STAR);
        ItemMeta leftTopMeta = leftTop.getItemMeta();
        leftTopMeta.setDisplayName("§d§lRütbe Sistemi");
        leftTopMeta.setLore(Arrays.asList("§7Sunucu rütbe sistemi", "§7Modern tasarım"));
        leftTop.setItemMeta(leftTopMeta);
        inv.setItem(0, leftTop);
        
        // Sağ üst köşe
        ItemStack rightTop = new ItemStack(Material.EMERALD);
        ItemMeta rightTopMeta = rightTop.getItemMeta();
        rightTopMeta.setDisplayName("§a§lBaşarılar");
        rightTopMeta.setLore(Arrays.asList("§7Rütbelerinizi yükseltin", "§7Yeni ayrıcalıklar kazanın"));
        rightTop.setItemMeta(rightTopMeta);
        inv.setItem(8, rightTop);
        
        // Alt orta
        ItemStack bottom = new ItemStack(Material.DIAMOND);
        ItemMeta bottomMeta = bottom.getItemMeta();
        bottomMeta.setDisplayName("§b§lRütbe Yükseltme");
        bottomMeta.setLore(Arrays.asList("§7Gereksinimleri karşıladığınızda", "§7otomatik olarak rütbeniz yükselir!"));
        bottom.setItemMeta(bottomMeta);
        inv.setItem(49, bottom);
        
        // Kapatma butonu
        ItemStack close = new ItemStack(Material.BARRIER);
        ItemMeta closeMeta = close.getItemMeta();
        closeMeta.setDisplayName("§c§lMenüyü Kapat");
        close.setItemMeta(closeMeta);
        inv.setItem(53, close);
    }
}