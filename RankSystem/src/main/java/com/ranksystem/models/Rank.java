package com.ranksystem.models;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public enum Rank {
    
    SAVASCI("Savaşçı", 1000, 3000, 10, Material.IRON_SWORD, 
            "&6&l⚔ SAVAŞÇI",
            "&7Savaş alanının cesur savaşçısı!",
            "&8▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬"),
    
    SOVALYE("Şövalye", 3000, 6000, 20, Material.DIAMOND_SWORD,
            "&b&l⚔ ŞÖVALYE",
            "&7Onurun ve gücün temsilcisi!",
            "&8▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬"),
    
    TERMINATOR("Terminatör", 5000, 10000, 30, Material.NETHERITE_SWORD,
            "&c&l☠ TERMİNATÖR",
            "&7Düşmanların korkulu rüyası!",
            "&8▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬"),
    
    SOUL("Soul", 100000, 50000, 100, Material.NETHER_STAR,
            "&5&l✦ SOUL",
            "&7Efsanevi güçlerin efendisi!",
            "&8▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
    
    private final String name;
    private final int requiredKills;
    private final double requiredMoney;
    private final int requiredPlaytime; // in hours
    private final Material displayItem;
    private final String displayName;
    private final String description;
    private final String separator;
    
    Rank(String name, int requiredKills, double requiredMoney, int requiredPlaytime, 
         Material displayItem, String displayName, String description, String separator) {
        this.name = name;
        this.requiredKills = requiredKills;
        this.requiredMoney = requiredMoney;
        this.requiredPlaytime = requiredPlaytime;
        this.displayItem = displayItem;
        this.displayName = displayName;
        this.description = description;
        this.separator = separator;
    }
    
    public String getName() {
        return name;
    }
    
    public int getRequiredKills() {
        return requiredKills;
    }
    
    public double getRequiredMoney() {
        return requiredMoney;
    }
    
    public int getRequiredPlaytime() {
        return requiredPlaytime;
    }
    
    public Material getDisplayItem() {
        return displayItem;
    }
    
    public ItemStack createMenuItem(int currentKills, double currentMoney, int currentPlaytime, boolean owned) {
        ItemStack item = new ItemStack(displayItem);
        ItemMeta meta = item.getItemMeta();
        
        if (meta != null) {
            meta.setDisplayName(displayName.replace("&", "§"));
            
            List<String> lore = new ArrayList<>();
            lore.add(separator.replace("&", "§"));
            lore.add("");
            lore.add(description.replace("&", "§"));
            lore.add("");
            lore.add("&7&l➤ &eGereksinimler:".replace("&", "§"));
            
            // Kills requirement
            String killsColor = currentKills >= requiredKills ? "&a" : "&c";
            lore.add(("  " + killsColor + "⚔ Öldürme: &f" + 
                     formatNumber(currentKills) + "&7/&6" + formatNumber(requiredKills)).replace("&", "§"));
            
            // Money requirement
            String moneyColor = currentMoney >= requiredMoney ? "&a" : "&c";
            lore.add(("  " + moneyColor + "⛃ Para: &f" + 
                     formatNumber((int)currentMoney) + "&7/&6" + formatNumber((int)requiredMoney)).replace("&", "§"));
            
            // Playtime requirement
            String playtimeColor = currentPlaytime >= requiredPlaytime ? "&a" : "&c";
            lore.add(("  " + playtimeColor + "⌚ Oyun Süresi: &f" + 
                     currentPlaytime + "&7/&6" + requiredPlaytime + " saat").replace("&", "§"));
            
            lore.add("");
            
            // Status
            if (owned) {
                lore.add("&a&l✔ SAHİP OLUNAN RÜTBE".replace("&", "§"));
                meta.addEnchant(Enchantment.DURABILITY, 1, true);
                meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            } else if (canUnlock(currentKills, currentMoney, currentPlaytime)) {
                lore.add("&e&l★ TIKLA VE SATIN AL!".replace("&", "§"));
                meta.addEnchant(Enchantment.DURABILITY, 1, true);
                meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            } else {
                lore.add("&c&l✘ GEREKSİNİMLER YETERSİZ".replace("&", "§"));
            }
            
            lore.add(separator.replace("&", "§"));
            
            meta.setLore(lore);
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
            item.setItemMeta(meta);
        }
        
        return item;
    }
    
    public boolean canUnlock(int currentKills, double currentMoney, int currentPlaytime) {
        return currentKills >= requiredKills && 
               currentMoney >= requiredMoney && 
               currentPlaytime >= requiredPlaytime;
    }
    
    private String formatNumber(int number) {
        if (number >= 1000000) {
            return String.format("%.1fM", number / 1000000.0);
        } else if (number >= 1000) {
            return String.format("%.1fK", number / 1000.0);
        }
        return String.valueOf(number);
    }
}
