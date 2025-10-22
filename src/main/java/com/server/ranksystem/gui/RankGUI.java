package com.server.ranksystem.gui;

import com.server.ranksystem.RankSystem;
import com.server.ranksystem.data.PlayerData;
import com.server.ranksystem.rank.Rank;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class RankGUI {
    
    private final RankSystem plugin;
    private final Player player;
    private final Inventory inventory;
    
    public RankGUI(RankSystem plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
        
        String title = ChatColor.translateAlternateColorCodes('&',
                plugin.getConfig().getString("messages.menu.title", "&d&lRÜTBE SİSTEMİ"));
        this.inventory = Bukkit.createInventory(null, 54, title);
        
        setupGUI();
    }
    
    private void setupGUI() {
        // Sınır dekorasyonu / Border decoration
        ItemStack border = createItem(Material.BLACK_STAINED_GLASS_PANE, " ", Collections.emptyList());
        for (int i = 0; i < 9; i++) {
            inventory.setItem(i, border);
            inventory.setItem(i + 45, border);
        }
        for (int i = 9; i < 45; i += 9) {
            inventory.setItem(i, border);
            inventory.setItem(i + 8, border);
        }
        
        // Oyuncu istatistikleri / Player stats
        addPlayerStats();
        
        // Rütbeleri ekle / Add ranks
        addRanks();
    }
    
    private void addPlayerStats() {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        double money = plugin.getEconomy().getBalance(player);
        
        String statsTitle = ChatColor.translateAlternateColorCodes('&',
                plugin.getConfig().getString("messages.menu.your_stats", "&e&lİstatistikleriniz:"));
        
        List<String> statsLore = new ArrayList<>();
        statsLore.add("");
        statsLore.add(formatMessage("messages.menu.kills", data.getKills()));
        statsLore.add(formatMessage("messages.menu.money", (int) money));
        statsLore.add(formatMessage("messages.menu.playtime", data.getPlaytimeHours()));
        statsLore.add("");
        
        ItemStack statsItem = createItem(Material.PLAYER_HEAD, statsTitle, statsLore);
        inventory.setItem(4, statsItem);
    }
    
    private void addRanks() {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        double playerMoney = plugin.getEconomy().getBalance(player);
        
        Collection<Rank> ranks = plugin.getRankManager().getAllRanks();
        int slot = 19; // İlk rütbe slotu / First rank slot
        
        int[] slots = {19, 21, 23, 25}; // Modern düzende yerleşim / Modern layout positions
        int index = 0;
        
        for (Rank rank : ranks) {
            if (index >= slots.length) break;
            
            boolean hasRank = data.hasRank(rank.getName());
            boolean meetsRequirements = checkRequirements(data, playerMoney, rank);
            
            ItemStack rankItem = createRankItem(rank, data, playerMoney, hasRank, meetsRequirements);
            inventory.setItem(slots[index], rankItem);
            
            index++;
        }
    }
    
    private ItemStack createRankItem(Rank rank, PlayerData data, double playerMoney, 
                                     boolean hasRank, boolean meetsRequirements) {
        Material material;
        String status;
        
        if (hasRank) {
            material = Material.EMERALD_BLOCK;
            status = ChatColor.translateAlternateColorCodes('&',
                    plugin.getConfig().getString("messages.menu.rank_unlocked", "&a&lAKTİF"));
        } else if (meetsRequirements) {
            material = Material.GOLD_BLOCK;
            status = ChatColor.translateAlternateColorCodes('&',
                    plugin.getConfig().getString("messages.menu.rank_available", "&e&lALINABİLİR"));
        } else {
            material = Material.REDSTONE_BLOCK;
            status = ChatColor.translateAlternateColorCodes('&',
                    plugin.getConfig().getString("messages.menu.rank_locked", "&c&lKİLİTLİ"));
        }
        
        List<String> lore = new ArrayList<>();
        lore.add("");
        lore.add(status);
        lore.add("");
        lore.add(ChatColor.translateAlternateColorCodes('&',
                plugin.getConfig().getString("messages.menu.requirements", "&6&lGEREKSİNİMLER:")));
        
        // Öldürme gereksinimleri / Kill requirements
        boolean killsOk = data.getKills() >= rank.getKillsRequired();
        String killStatus = killsOk ? 
                plugin.getConfig().getString("messages.menu.status_completed", "&a✔") :
                plugin.getConfig().getString("messages.menu.status_incomplete", "&c✘");
        lore.add(formatRequirement("messages.menu.requirement_kills", 
                data.getKills(), rank.getKillsRequired(), killStatus));
        
        // Para gereksinimleri / Money requirements
        boolean moneyOk = playerMoney >= rank.getMoneyRequired();
        String moneyStatus = moneyOk ?
                plugin.getConfig().getString("messages.menu.status_completed", "&a✔") :
                plugin.getConfig().getString("messages.menu.status_incomplete", "&c✘");
        lore.add(formatRequirement("messages.menu.requirement_money",
                (int) playerMoney, (int) rank.getMoneyRequired(), moneyStatus));
        
        // Oyun süresi gereksinimleri / Playtime requirements
        boolean playtimeOk = data.getPlaytime() >= rank.getPlaytimeRequired();
        String playtimeStatus = playtimeOk ?
                plugin.getConfig().getString("messages.menu.status_completed", "&a✔") :
                plugin.getConfig().getString("messages.menu.status_incomplete", "&c✘");
        lore.add(formatRequirement("messages.menu.requirement_playtime",
                data.getPlaytimeHours(), rank.getPlaytimeRequiredHours(), playtimeStatus));
        
        lore.add("");
        
        if (!hasRank && meetsRequirements) {
            lore.add(ChatColor.translateAlternateColorCodes('&',
                    plugin.getConfig().getString("messages.menu.click_to_claim", "&a&lTıkla ve Al!")));
        }
        
        return createItem(material, rank.getDisplayName(), lore);
    }
    
    private boolean checkRequirements(PlayerData data, double playerMoney, Rank rank) {
        return data.getKills() >= rank.getKillsRequired() &&
               playerMoney >= rank.getMoneyRequired() &&
               data.getPlaytime() >= rank.getPlaytimeRequired();
    }
    
    private ItemStack createItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            List<String> coloredLore = new ArrayList<>();
            for (String line : lore) {
                coloredLore.add(ChatColor.translateAlternateColorCodes('&', line));
            }
            meta.setLore(coloredLore);
            item.setItemMeta(meta);
        }
        return item;
    }
    
    private String formatMessage(String path, Object value) {
        String message = plugin.getConfig().getString(path, "");
        if (path.contains("playtime")) {
            message = message.replace("{playtime}", String.valueOf(value));
        } else if (path.contains("kills")) {
            message = message.replace("{kills}", String.valueOf(value));
        } else if (path.contains("money")) {
            message = message.replace("{money}", String.valueOf(value));
        }
        return ChatColor.translateAlternateColorCodes('&', message);
    }
    
    private String formatRequirement(String path, Object current, Object required, String status) {
        String message = plugin.getConfig().getString(path, "");
        message = message.replace("{current}", String.valueOf(current));
        message = message.replace("{required}", String.valueOf(required));
        message = message.replace("{status}", status);
        return ChatColor.translateAlternateColorCodes('&', message);
    }
    
    public void open() {
        player.openInventory(inventory);
    }
    
    public Inventory getInventory() {
        return inventory;
    }
}
