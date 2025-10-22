package com.ranksystem.gui;

import com.ranksystem.PlayerData;
import com.ranksystem.Rank;
import com.ranksystem.RankSystem;
import org.bukkit.Bukkit;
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
    private final Player player;
    private final Inventory inventory;
    
    public RankMenu(RankSystem plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
        this.inventory = Bukkit.createInventory(null, 54, "§6§lRütbe Sistemi");
        setupMenu();
    }
    
    private void setupMenu() {
        // Pencere çerçevesi
        ItemStack border = createItem(Material.BLACK_STAINED_GLASS_PANE, " ", new ArrayList<>());
        for (int i = 0; i < 54; i++) {
            if (i < 9 || i > 44 || i % 9 == 0 || i % 9 == 8) {
                inventory.setItem(i, border);
            }
        }
        
        // Başlık
        ItemStack title = createItem(Material.NETHER_STAR, "§6§lRÜTBE SİSTEMİ", Arrays.asList(
            "§7Mevcut rütbenizi ve ilerlemenizi görün",
            "§7Yeni rütbeler için gerekli şartları kontrol edin"
        ));
        inventory.setItem(4, title);
        
        // Oyuncu bilgileri
        plugin.getPlayerDataManager().getPlayerData(player.getUniqueId()).thenAccept(playerData -> {
            if (playerData != null) {
                updatePlayerInfo(playerData);
                updateRankSlots(playerData);
            }
        });
    }
    
    private void updatePlayerInfo(PlayerData playerData) {
        // Mevcut rütbe bilgisi
        ItemStack currentRank = createItem(
            playerData.getCurrentRank().getIcon(),
            "§a§lMevcut Rütbe: " + playerData.getCurrentRank().getDisplayName(),
            Arrays.asList(
                "§7Öldürme: §c" + playerData.getKills(),
                "§7Para: §6" + playerData.getMoney(),
                "§7Oyun Süresi: §b" + playerData.getFormattedPlaytime()
            )
        );
        inventory.setItem(13, currentRank);
        
        // İstatistikler
        ItemStack stats = createItem(Material.BOOK, "§e§lİstatistikleriniz", Arrays.asList(
            "§7Toplam Öldürme: §c" + playerData.getKills(),
            "§7Toplam Para: §6" + playerData.getMoney(),
            "§7Toplam Oyun Süresi: §b" + playerData.getFormattedPlaytime(),
            "",
            "§7Son Görülme: §f" + formatTime(System.currentTimeMillis() - playerData.getLastSeen())
        ));
        inventory.setItem(22, stats);
    }
    
    private void updateRankSlots(PlayerData playerData) {
        int slot = 28;
        
        for (Rank rank : Rank.values()) {
            if (rank == Rank.DEFAULT) continue;
            
            List<String> lore = new ArrayList<>();
            lore.add("§7Gerekli Öldürme: §c" + rank.getRequiredKills());
            lore.add("§7Gerekli Para: §6" + rank.getRequiredMoney());
            lore.add("§7Gerekli Oyun Süresi: §b" + rank.getRequiredPlaytime() + " saat");
            lore.add("");
            
            if (rank == playerData.getCurrentRank()) {
                lore.add("§a§l✓ Mevcut Rütbeniz");
            } else if (playerData.canUpgradeTo(rank)) {
                lore.add("§a§l✓ Bu rütbeye yükselebilirsiniz!");
            } else {
                lore.add("§c§l✗ Gereksinimler karşılanmamış");
                
                // Eksik gereksinimleri göster
                if (playerData.getKills() < rank.getRequiredKills()) {
                    lore.add("§7- Öldürme: §c" + (rank.getRequiredKills() - playerData.getKills()) + " eksik");
                }
                if (playerData.getMoney() < rank.getRequiredMoney()) {
                    lore.add("§7- Para: §6" + (rank.getRequiredMoney() - playerData.getMoney()) + " eksik");
                }
                if ((playerData.getPlaytime() / (1000 * 60 * 60)) < rank.getRequiredPlaytime()) {
                    long missingHours = rank.getRequiredPlaytime() - (playerData.getPlaytime() / (1000 * 60 * 60));
                    lore.add("§7- Oyun Süresi: §b" + missingHours + " saat eksik");
                }
            }
            
            ItemStack rankItem = createItem(rank.getIcon(), rank.getDisplayName(), lore);
            inventory.setItem(slot, rankItem);
            
            slot += 2;
            if (slot > 34) break;
        }
        
        // Kapatma butonu
        ItemStack closeButton = createItem(Material.BARRIER, "§c§lMenüyü Kapat", Arrays.asList(
            "§7Bu menüyü kapatmak için tıklayın"
        ));
        inventory.setItem(49, closeButton);
        
        // Yardım butonu
        ItemStack helpButton = createItem(Material.KNOWLEDGE_BOOK, "§e§lYardım", Arrays.asList(
            "§7Rütbe sistemi hakkında bilgi",
            "§7Gereksinimler:",
            "§7• Öldürme: Diğer oyuncuları öldürün",
            "§7• Para: Ekonomi sisteminden para kazanın",
            "§7• Oyun Süresi: Sunucuda zaman geçirin"
        ));
        inventory.setItem(45, helpButton);
    }
    
    private ItemStack createItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }
    
    private String formatTime(long milliseconds) {
        long seconds = milliseconds / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;
        
        if (days > 0) {
            return days + " gün önce";
        } else if (hours > 0) {
            return hours + " saat önce";
        } else if (minutes > 0) {
            return minutes + " dakika önce";
        } else {
            return "Az önce";
        }
    }
    
    public void openMenu() {
        player.openInventory(inventory);
    }
}