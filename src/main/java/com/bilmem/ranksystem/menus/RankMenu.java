package com.bilmem.ranksystem.menus;

import com.bilmem.ranksystem.RankSystem;
import com.bilmem.ranksystem.models.PlayerData;
import com.bilmem.ranksystem.models.Rank;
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
        this.inventory = Bukkit.createInventory(null, 54, "§6⚔ §eRütbe Sistemi §6⚔");
        setupMenu();
    }
    
    private void setupMenu() {
        PlayerData playerData = plugin.getPlayerDataManager().getOrCreatePlayerData(player);
        
        // Dekoratif camlar
        fillGlass();
        
        // Oyuncu bilgileri
        setupPlayerInfo(playerData);
        
        // Rütbeler
        setupRanks(playerData);
        
        // Kapatma butonu
        setupCloseButton();
    }
    
    private void fillGlass() {
        ItemStack glass = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta glassMeta = glass.getItemMeta();
        glassMeta.setDisplayName(" ");
        glass.setItemMeta(glassMeta);
        
        // Kenarları doldur
        for (int i = 0; i < 9; i++) {
            inventory.setItem(i, glass.clone());
            inventory.setItem(i + 45, glass.clone());
        }
        
        for (int i = 0; i < 6; i++) {
            inventory.setItem(i * 9, glass.clone());
            inventory.setItem(i * 9 + 8, glass.clone());
        }
    }
    
    private void setupPlayerInfo(PlayerData playerData) {
        // Oyuncu kafası ve bilgileri
        ItemStack playerHead = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta headMeta = playerHead.getItemMeta();
        headMeta.setDisplayName("§a" + player.getName());
        headMeta.setLore(Arrays.asList(
            "§7Mevcut Rütbe: " + getCurrentRankDisplay(playerData),
            "§7Öldürme: §f" + playerData.getKills(),
            "§7Para: §f" + playerData.getMoney(),
            "§7Oyun Süresi: §f" + playerData.getFormattedPlaytime(),
            "",
            "§eRütbelerinizi yükseltmek için",
            "§egereksinimleri tamamlayın!"
        ));
        playerHead.setItemMeta(headMeta);
        inventory.setItem(4, playerHead);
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
    
    private void setupRanks(PlayerData playerData) {
        List<Rank> ranks = plugin.getRankManager().getAllRanks();
        int[] slots = {19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43};
        
        for (int i = 0; i < ranks.size() && i < slots.length; i++) {
            Rank rank = ranks.get(i);
            ItemStack rankItem = createRankItem(rank, playerData);
            inventory.setItem(slots[i], rankItem);
        }
    }
    
    private ItemStack createRankItem(Rank rank, PlayerData playerData) {
        ItemStack item = rank.getIconItem().clone();
        ItemMeta meta = item.getItemMeta();
        
        // Rütbe durumunu kontrol et
        boolean canUnlock = rank.canUnlock(playerData.getKills(), playerData.getMoney(), playerData.getPlaytimeInHours());
        boolean isCurrent = rank.getName().equals(playerData.getCurrentRank());
        boolean isUnlocked = isUnlockedRank(rank, playerData);
        
        // Rütbe adını güncelle
        String displayName = meta.getDisplayName();
        if (isCurrent) {
            displayName = "§a✓ " + displayName + " §a(Mevcut)";
        } else if (isUnlocked) {
            displayName = "§a✓ " + displayName + " §a(Açık)";
        } else if (canUnlock) {
            displayName = "§e⚡ " + displayName + " §e(Açılabilir)";
        } else {
            displayName = "§c✗ " + displayName + " §c(Kilitli)";
        }
        meta.setDisplayName(displayName);
        
        // Lore'u güncelle
        List<String> lore = new ArrayList<>(rank.getLore());
        lore.add("");
        lore.add("§7Durum: " + getRankStatus(isCurrent, isUnlocked, canUnlock));
        lore.add("");
        lore.add(rank.getProgressText(playerData.getKills(), playerData.getMoney(), playerData.getPlaytimeInHours()));
        
        meta.setLore(lore);
        item.setItemMeta(meta);
        
        return item;
    }
    
    private boolean isUnlockedRank(Rank rank, PlayerData playerData) {
        // Eğer mevcut rütbe bu rütbeden daha yüksekse veya eşitse, bu rütbe açıktır
        String currentRankName = playerData.getCurrentRank();
        if (currentRankName.equals("none")) return false;
        
        Rank currentRank = plugin.getRankManager().getRank(currentRankName);
        if (currentRank == null) return false;
        
        return currentRank.getPriority() >= rank.getPriority();
    }
    
    private String getRankStatus(boolean isCurrent, boolean isUnlocked, boolean canUnlock) {
        if (isCurrent) {
            return "§aMevcut Rütbe";
        } else if (isUnlocked) {
            return "§aAçık";
        } else if (canUnlock) {
            return "§eAçılabilir";
        } else {
            return "§cKilitli";
        }
    }
    
    private void setupCloseButton() {
        ItemStack closeButton = new ItemStack(Material.BARRIER);
        ItemMeta closeMeta = closeButton.getItemMeta();
        closeMeta.setDisplayName("§cMenüyü Kapat");
        closeMeta.setLore(Arrays.asList(
            "§7Menüyü kapatmak için tıklayın"
        ));
        closeButton.setItemMeta(closeMeta);
        inventory.setItem(49, closeButton);
    }
    
    public void open() {
        player.openInventory(inventory);
    }
    
    public Inventory getInventory() {
        return inventory;
    }
}