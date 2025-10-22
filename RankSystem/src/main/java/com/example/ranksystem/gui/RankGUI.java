package com.example.ranksystem.gui;

import com.example.ranksystem.RankSystemPlugin;
import com.example.ranksystem.models.PlayerData;
import com.example.ranksystem.models.Rank;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class RankGUI {
    private final RankSystemPlugin plugin;
    
    public RankGUI(RankSystemPlugin plugin) {
        this.plugin = plugin;
    }
    
    public void openRankMenu(Player player) {
        String title = colorize(plugin.getConfig().getString("gui.title", "&8» &6&lRÜTBE SİSTEMİ &8«"));
        int size = plugin.getConfig().getInt("gui.size", 54);
        
        Inventory inventory = Bukkit.createInventory(null, size, title);
        
        PlayerData playerData = plugin.getDataManager().getPlayerData(player.getUniqueId());
        playerData.updatePlaytime();
        double playerMoney = plugin.getEconomyManager().getBalance(player);
        
        // Dekoratif camlar
        fillBorders(inventory);
        
        // Mevcut rütbe bilgisi
        addCurrentRankInfo(inventory, player, playerData, playerMoney);
        
        // Rütbe kartları
        addRankCards(inventory, playerData, playerMoney);
        
        // Bilgi paneli
        addInfoPanel(inventory, playerData, playerMoney);
        
        player.openInventory(inventory);
    }
    
    private void fillBorders(Inventory inventory) {
        ItemStack glass = createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);
        
        // Üst ve alt sıra
        for (int i = 0; i < 9; i++) {
            inventory.setItem(i, glass);
            inventory.setItem(inventory.getSize() - 9 + i, glass);
        }
        
        // Yan sütunlar
        for (int i = 9; i < inventory.getSize() - 9; i += 9) {
            inventory.setItem(i, glass);
            inventory.setItem(i + 8, glass);
        }
    }
    
    private void addCurrentRankInfo(Inventory inventory, Player player, PlayerData playerData, double playerMoney) {
        String currentRankName = playerData.getCurrentRank();
        Rank currentRank = plugin.getRankManager().getRank(currentRankName);
        
        Material material = Material.PLAYER_HEAD;
        String displayName = "&6&l" + player.getName() + " &f- Oyuncu Bilgileri";
        
        List<String> lore = new ArrayList<>();
        lore.add("");
        lore.add("&7▸ &fMevcut Rütbe: " + (currentRank != null ? currentRank.getDisplayName() : "&cYok"));
        lore.add("&7▸ &fÖldürme Sayısı: &a" + playerData.getKills());
        lore.add("&7▸ &fPara Miktarı: &e" + String.format("%.2f", playerMoney));
        lore.add("&7▸ &fOyun Süresi: &b" + plugin.getRankManager().formatTime(playerData.getTotalPlaytime()));
        lore.add("");
        
        ItemStack item = createItem(material, displayName, lore);
        inventory.setItem(4, item);
    }
    
    private void addRankCards(Inventory inventory, PlayerData playerData, double playerMoney) {
        List<String> rankOrder = plugin.getRankManager().getRankOrder();
        int[] slots = {19, 21, 23, 25}; // Rütbe kartlarının konumları
        
        for (int i = 0; i < Math.min(rankOrder.size(), slots.length); i++) {
            String rankName = rankOrder.get(i);
            Rank rank = plugin.getRankManager().getRank(rankName);
            if (rank == null) continue;
            
            boolean hasRank = playerData.getCurrentRank().equals(rankName);
            boolean canUpgrade = rank.canUpgrade(playerData.getKills(), playerMoney, playerData.getTotalPlaytime());
            
            Material material = rank.getMaterial();
            String displayName = rank.getDisplayName();
            
            List<String> lore = new ArrayList<>();
            lore.add("");
            lore.add("&7▸ &fGerekli Öldürme: &c" + rank.getKills());
            lore.add("&7▸ &fGerekli Para: &e" + String.format("%.0f", rank.getMoney()));
            lore.add("&7▸ &fGerekli Süre: &b" + plugin.getRankManager().formatTime(rank.getPlaytime()));
            lore.add("");
            
            if (hasRank) {
                lore.add("&a&l✓ &aSahip olduğunuz rütbe!");
                material = Material.LIME_STAINED_GLASS_PANE;
            } else if (canUpgrade) {
                lore.add("&e&l! &eYükseltilebilir rütbe!");
                lore.add("&7Tıklayarak yükseltin!");
            } else {
                lore.add("&c&l✗ &cGereksinimler karşılanmıyor");
                
                // Eksik gereksinimler
                if (playerData.getKills() < rank.getKills()) {
                    lore.add("&7  - &cEksik Öldürme: &f" + (rank.getKills() - playerData.getKills()));
                }
                if (playerMoney < rank.getMoney()) {
                    lore.add("&7  - &cEksik Para: &f" + String.format("%.0f", rank.getMoney() - playerMoney));
                }
                if (playerData.getTotalPlaytime() < rank.getPlaytime()) {
                    long missingTime = rank.getPlaytime() - playerData.getTotalPlaytime();
                    lore.add("&7  - &cEksik Süre: &f" + plugin.getRankManager().formatTime(missingTime));
                }
            }
            
            lore.add("");
            
            ItemStack item = createItem(material, displayName, lore);
            inventory.setItem(slots[i], item);
        }
    }
    
    private void addInfoPanel(Inventory inventory, PlayerData playerData, double playerMoney) {
        // İstatistik paneli
        ItemStack statsItem = createItem(Material.BOOK, "&6&lİstatistikler", List.of(
            "",
            "&7▸ &fToplam Öldürme: &a" + playerData.getKills(),
            "&7▸ &fToplam Para: &e" + String.format("%.2f", playerMoney),
            "&7▸ &fToplam Oyun Süresi: &b" + plugin.getRankManager().formatTime(playerData.getTotalPlaytime()),
            ""
        ));
        inventory.setItem(48, statsItem);
        
        // Yenile butonu
        ItemStack refreshItem = createItem(Material.EMERALD, "&a&lYenile", List.of(
            "",
            "&7Rütbe menüsünü yeniler",
            "&7ve ilerlemenizi kontrol eder.",
            "",
            "&eRütbe yükseltmek için tıklayın!"
        ));
        inventory.setItem(49, refreshItem);
        
        // Kapat butonu
        ItemStack closeItem = createItem(Material.BARRIER, "&c&lKapat", List.of(
            "",
            "&7Menüyü kapatır.",
            ""
        ));
        inventory.setItem(50, closeItem);
    }
    
    private ItemStack createItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        
        if (meta != null) {
            meta.setDisplayName(colorize(name));
            
            if (lore != null) {
                List<String> colorizedLore = new ArrayList<>();
                for (String line : lore) {
                    colorizedLore.add(colorize(line));
                }
                meta.setLore(colorizedLore);
            }
            
            item.setItemMeta(meta);
        }
        
        return item;
    }
    
    private String colorize(String text) {
        return text.replace("&", "§");
    }
}