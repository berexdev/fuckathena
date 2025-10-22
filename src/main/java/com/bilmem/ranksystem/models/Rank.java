package com.bilmem.ranksystem.models;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;

public class Rank {
    
    private final String name;
    private final String displayName;
    private final Material icon;
    private final int requiredKills;
    private final int requiredMoney;
    private final int requiredPlaytime; // saat cinsinden
    private final List<String> lore;
    private final int priority;
    
    public Rank(String name, String displayName, Material icon, int requiredKills, 
                int requiredMoney, int requiredPlaytime, List<String> lore, int priority) {
        this.name = name;
        this.displayName = displayName;
        this.icon = icon;
        this.requiredKills = requiredKills;
        this.requiredMoney = requiredMoney;
        this.requiredPlaytime = requiredPlaytime;
        this.lore = lore;
        this.priority = priority;
    }
    
    public String getName() {
        return name;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public Material getIcon() {
        return icon;
    }
    
    public int getRequiredKills() {
        return requiredKills;
    }
    
    public int getRequiredMoney() {
        return requiredMoney;
    }
    
    public int getRequiredPlaytime() {
        return requiredPlaytime;
    }
    
    public List<String> getLore() {
        return lore;
    }
    
    public int getPriority() {
        return priority;
    }
    
    public ItemStack getIconItem() {
        ItemStack item = new ItemStack(icon);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(displayName);
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }
    
    public boolean canUnlock(int kills, int money, int playtime) {
        return kills >= requiredKills && money >= requiredMoney && playtime >= requiredPlaytime;
    }
    
    public String getProgressText(int kills, int money, int playtime) {
        StringBuilder progress = new StringBuilder();
        progress.append("§7Gereksinimler:\n");
        
        // Öldürme sayısı
        String killStatus = kills >= requiredKills ? "§a✓" : "§c✗";
        progress.append(killStatus).append(" §7Öldürme: §f").append(kills).append("§7/").append(requiredKills).append("\n");
        
        // Para
        String moneyStatus = money >= requiredMoney ? "§a✓" : "§c✗";
        progress.append(moneyStatus).append(" §7Para: §f").append(money).append("§7/").append(requiredMoney).append("\n");
        
        // Oyun süresi
        String timeStatus = playtime >= requiredPlaytime ? "§a✓" : "§c✗";
        progress.append(timeStatus).append(" §7Oyun Süresi: §f").append(playtime).append("§7/").append(requiredPlaytime).append(" saat");
        
        return progress.toString();
    }
}