package com.ranksystem.gui;

import com.ranksystem.RankSystemPlugin;
import com.ranksystem.models.PlayerData;
import com.ranksystem.models.Rank;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class RankMenu {
    
    private final RankSystemPlugin plugin;
    
    public RankMenu(RankSystemPlugin plugin) {
        this.plugin = plugin;
    }
    
    public void openMenu(Player player) {
        String title = plugin.getMessage("menu-title");
        Inventory inv = Bukkit.createInventory(null, 54, title);
        
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        int kills = data.getKills();
        double money = plugin.getEconomy() != null ? plugin.getEconomy().getBalance(player) : 0;
        int playtime = plugin.getDataManager().getCurrentPlaytimeHours(player);
        
        // Decorative borders
        ItemStack borderItem = createBorderItem();
        
        // Top border
        for (int i = 0; i < 9; i++) {
            inv.setItem(i, borderItem);
        }
        
        // Bottom border
        for (int i = 45; i < 54; i++) {
            inv.setItem(i, borderItem);
        }
        
        // Side borders
        inv.setItem(9, borderItem);
        inv.setItem(18, borderItem);
        inv.setItem(27, borderItem);
        inv.setItem(36, borderItem);
        inv.setItem(17, borderItem);
        inv.setItem(26, borderItem);
        inv.setItem(35, borderItem);
        inv.setItem(44, borderItem);
        
        // Player stats item
        inv.setItem(4, createStatsItem(player, kills, money, playtime));
        
        // Rank items in a beautiful layout
        inv.setItem(20, Rank.SAVASCI.createMenuItem(kills, money, playtime, data.hasRank(Rank.SAVASCI)));
        inv.setItem(22, Rank.SOVALYE.createMenuItem(kills, money, playtime, data.hasRank(Rank.SOVALYE)));
        inv.setItem(24, Rank.TERMINATOR.createMenuItem(kills, money, playtime, data.hasRank(Rank.TERMINATOR)));
        inv.setItem(31, Rank.SOUL.createMenuItem(kills, money, playtime, data.hasRank(Rank.SOUL)));
        
        // Info item
        inv.setItem(49, createInfoItem());
        
        player.openInventory(inv);
        player.playSound(player.getLocation(), Sound.BLOCK_CHEST_OPEN, 1.0f, 1.0f);
    }
    
    private ItemStack createBorderItem() {
        ItemStack item = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("§8");
            item.setItemMeta(meta);
        }
        return item;
    }
    
    private ItemStack createStatsItem(Player player, int kills, double money, int playtime) {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta meta = item.getItemMeta();
        
        if (meta != null) {
            meta.setDisplayName("§6§l⚡ İSTATİSTİKLERİN");
            meta.setLore(Arrays.asList(
                "§8▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬",
                "",
                "§7Oyuncu: §e" + player.getName(),
                "",
                "§6⚔ §7Öldürme: §f" + formatNumber(kills),
                "§6⛃ §7Para: §f" + formatNumber((int)money),
                "§6⌚ §7Oyun Süresi: §f" + playtime + " saat",
                "",
                "§8▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬"
            ));
            item.setItemMeta(meta);
        }
        
        return item;
    }
    
    private ItemStack createInfoItem() {
        ItemStack item = new ItemStack(Material.BOOK);
        ItemMeta meta = item.getItemMeta();
        
        if (meta != null) {
            meta.setDisplayName("§e§l❓ BİLGİ");
            meta.setLore(Arrays.asList(
                "§8▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬",
                "",
                "§7Rütbeleri satın almak için",
                "§7gerekli koşulları sağlamalısınız!",
                "",
                "§e★ §7Bir rütbeye tıklayarak",
                "§7satın alabilirsiniz.",
                "",
                "§c❤ §7İyi oyunlar!",
                "",
                "§8▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬"
            ));
            item.setItemMeta(meta);
        }
        
        return item;
    }
    
    public void handleClick(Player player, ItemStack clickedItem) {
        if (clickedItem == null || !clickedItem.hasItemMeta()) {
            return;
        }
        
        String displayName = clickedItem.getItemMeta().getDisplayName();
        Rank clickedRank = null;
        
        for (Rank rank : Rank.values()) {
            if (displayName.contains(rank.getName().toUpperCase())) {
                clickedRank = rank;
                break;
            }
        }
        
        if (clickedRank == null) {
            return;
        }
        
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        // Check if already owned
        if (data.hasRank(clickedRank)) {
            player.sendMessage(plugin.getMessage("prefix") + plugin.getMessage("rank-already-owned"));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            return;
        }
        
        int kills = data.getKills();
        double money = plugin.getEconomy() != null ? plugin.getEconomy().getBalance(player) : 0;
        int playtime = plugin.getDataManager().getCurrentPlaytimeHours(player);
        
        // Check if requirements are met
        if (!clickedRank.canUnlock(kills, money, playtime)) {
            player.sendMessage(plugin.getMessage("prefix") + plugin.getMessage("insufficient-requirements"));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            return;
        }
        
        // Withdraw money
        Economy economy = plugin.getEconomy();
        if (economy != null) {
            if (economy.getBalance(player) >= clickedRank.getRequiredMoney()) {
                economy.withdrawPlayer(player, clickedRank.getRequiredMoney());
            } else {
                player.sendMessage(plugin.getMessage("prefix") + "§cYeterli paranız yok!");
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                return;
            }
        }
        
        // Grant rank
        data.addRank(clickedRank);
        plugin.getDataManager().savePlayerData(player.getUniqueId());
        
        // Success message
        String message = plugin.getMessage("rank-up").replace("%rank%", clickedRank.getName());
        player.sendMessage(plugin.getMessage("prefix") + message);
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.2f);
        
        // Firework effect
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1.0f, 1.0f);
        
        // Refresh menu
        player.closeInventory();
        Bukkit.getScheduler().runTaskLater(plugin, () -> openMenu(player), 5L);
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
