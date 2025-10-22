package com.rankplugin.gui;

import com.rankplugin.RankPlugin;
import com.rankplugin.data.PlayerData;
import com.rankplugin.ranks.Rank;
import com.rankplugin.ranks.RankManager;
import com.rankplugin.utils.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class RankMenu {
    
    private final RankPlugin plugin;
    private final Player player;
    private final PlayerData playerData;
    private Inventory inventory;
    
    public RankMenu(RankPlugin plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
        this.playerData = plugin.getDataManager().getPlayerData(player.getUniqueId());
        createMenu();
    }
    
    private void createMenu() {
        String title = plugin.getConfigManager().getMessage("rank-menu-title");
        inventory = Bukkit.createInventory(null, 54, title);
        
        // Update playtime before showing
        plugin.getDataManager().updatePlaytime(player.getUniqueId());
        
        // Fill background with glass panes
        ItemStack backgroundGlass = new ItemBuilder(Material.BLACK_STAINED_GLASS_PANE)
                .setName(" ")
                .build();
        
        for (int i = 0; i < 54; i++) {
            inventory.setItem(i, backgroundGlass);
        }
        
        // Add decorative borders
        ItemStack borderGlass = new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE)
                .setName(" ")
                .build();
        
        // Top and bottom rows
        for (int i = 0; i < 9; i++) {
            inventory.setItem(i, borderGlass);
            inventory.setItem(45 + i, borderGlass);
        }
        
        // Side columns
        for (int i = 0; i < 6; i++) {
            inventory.setItem(i * 9, borderGlass);
            inventory.setItem(i * 9 + 8, borderGlass);
        }
        
        // Display ranks
        displayRanks();
        
        // Add player info
        displayPlayerInfo();
        
        // Add close button
        ItemStack closeButton = new ItemBuilder(Material.BARRIER)
                .setName(ChatColor.RED + "✖ Kapat")
                .setLore(ChatColor.GRAY + "Menüyü kapatmak için tıkla")
                .build();
        inventory.setItem(49, closeButton);
    }
    
    private void displayRanks() {
        List<Rank> ranks = plugin.getRankManager().getAllRanks();
        RankManager rankManager = plugin.getRankManager();
        Rank currentRank = rankManager.getPlayerRank(playerData);
        
        int[] slots = {20, 21, 22, 23, 24, 29, 30, 31, 32, 33}; // Center slots for ranks
        int slotIndex = 0;
        
        for (Rank rank : ranks) {
            if (slotIndex >= slots.length) break;
            
            boolean isCurrentRank = rank.equals(currentRank);
            boolean isUnlocked = rank.getPriority() <= currentRank.getPriority();
            boolean isNextRank = rank.equals(rankManager.getNextRank(currentRank));
            
            Material material;
            List<String> lore = new ArrayList<>();
            
            if (isCurrentRank) {
                material = Material.DIAMOND;
                lore.add(ChatColor.GREEN + "✔ " + ChatColor.YELLOW + "Mevcut Rütben");
                lore.add("");
            } else if (isUnlocked) {
                material = Material.EMERALD;
                lore.add(ChatColor.GREEN + "✔ " + ChatColor.GRAY + "Kilidi Açık");
                lore.add("");
            } else if (isNextRank) {
                material = Material.GOLD_INGOT;
                lore.add(ChatColor.GOLD + "➤ " + ChatColor.YELLOW + "Sonraki Rütbe");
                lore.add("");
                
                if (rank.hasRequirements()) {
                    Rank.RankRequirements req = rank.getRequirements();
                    lore.add(ChatColor.YELLOW + "Gereksinimler:");
                    
                    // Kills
                    boolean killsMet = playerData.getKills() >= req.getKills();
                    String killsColor = killsMet ? ChatColor.GREEN.toString() : ChatColor.RED.toString();
                    lore.add(ChatColor.GRAY + "➤ Öldürme: " + killsColor + playerData.getKills() + 
                            ChatColor.GRAY + "/" + ChatColor.GOLD + req.getKills() + 
                            " " + (killsMet ? ChatColor.GREEN + "✔" : ChatColor.RED + "✖"));
                    
                    // Money
                    boolean moneyMet = playerData.getMoney() >= req.getMoney();
                    String moneyColor = moneyMet ? ChatColor.GREEN.toString() : ChatColor.RED.toString();
                    lore.add(ChatColor.GRAY + "➤ Para: " + moneyColor + String.format("%.0f", playerData.getMoney()) + 
                            ChatColor.GRAY + "/" + ChatColor.GOLD + String.format("%.0f", req.getMoney()) + 
                            " " + (moneyMet ? ChatColor.GREEN + "✔" : ChatColor.RED + "✖"));
                    
                    // Playtime
                    boolean playtimeMet = playerData.getPlaytimeHours() >= req.getPlaytimeHours();
                    String playtimeColor = playtimeMet ? ChatColor.GREEN.toString() : ChatColor.RED.toString();
                    lore.add(ChatColor.GRAY + "➤ Oyun Süresi: " + playtimeColor + playerData.getPlaytimeHours() + 
                            ChatColor.GRAY + "/" + ChatColor.GOLD + req.getPlaytimeHours() + 
                            " saat " + (playtimeMet ? ChatColor.GREEN + "✔" : ChatColor.RED + "✖"));
                    
                    lore.add("");
                    if (rankManager.canRankUp(playerData)) {
                        lore.add(ChatColor.GREEN + "▶ " + ChatColor.BOLD + "Rütbe atlamak için tıkla!");
                    } else {
                        lore.add(ChatColor.RED + "✖ " + ChatColor.GRAY + "Henüz hazır değilsin");
                    }
                }
            } else {
                material = Material.COAL;
                lore.add(ChatColor.RED + "✖ " + ChatColor.GRAY + "Kilitli");
                lore.add("");
                
                if (rank.hasRequirements()) {
                    Rank.RankRequirements req = rank.getRequirements();
                    lore.add(ChatColor.DARK_GRAY + "Gereksinimler:");
                    lore.add(ChatColor.DARK_GRAY + "➤ " + req.getKills() + " öldürme");
                    lore.add(ChatColor.DARK_GRAY + "➤ " + String.format("%.0f", req.getMoney()) + " para");
                    lore.add(ChatColor.DARK_GRAY + "➤ " + req.getPlaytimeHours() + " saat");
                }
            }
            
            ItemBuilder itemBuilder = new ItemBuilder(material)
                    .setName(rank.getPrefix() + " " + rank.getName())
                    .setLore(lore);
            
            if (isCurrentRank) {
                itemBuilder.addEnchant(Enchantment.DURABILITY, 1)
                          .addFlag(ItemFlag.HIDE_ENCHANTS);
            }
            
            inventory.setItem(slots[slotIndex], itemBuilder.build());
            slotIndex++;
        }
    }
    
    private void displayPlayerInfo() {
        // Player head with stats
        List<String> statsLore = new ArrayList<>();
        statsLore.add(ChatColor.GRAY + "━━━━━━━━━━━━━━━━━━");
        statsLore.add(ChatColor.YELLOW + "İstatistikler:");
        statsLore.add("");
        statsLore.add(ChatColor.AQUA + "◆ " + ChatColor.WHITE + "Öldürme: " + ChatColor.GREEN + playerData.getKills());
        statsLore.add(ChatColor.GOLD + "◆ " + ChatColor.WHITE + "Para: " + ChatColor.GREEN + String.format("%.0f", playerData.getMoney()));
        statsLore.add(ChatColor.LIGHT_PURPLE + "◆ " + ChatColor.WHITE + "Oyun Süresi: " + ChatColor.GREEN + playerData.getPlaytimeHours() + " saat");
        statsLore.add(ChatColor.GRAY + "━━━━━━━━━━━━━━━━━━");
        
        ItemStack playerHead = new ItemBuilder(Material.PLAYER_HEAD)
                .setName(ChatColor.AQUA + player.getName() + "'in Profili")
                .setLore(statsLore)
                .setSkullOwner(player.getName())
                .build();
        
        inventory.setItem(13, playerHead);
    }
    
    public void open() {
        player.openInventory(inventory);
        player.playSound(player.getLocation(), Sound.BLOCK_ENDER_CHEST_OPEN, 0.5f, 1.0f);
    }
    
    public Inventory getInventory() {
        return inventory;
    }
}