package com.example.rutbe;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class GUIManager implements Listener {
    private final RutbePlugin plugin;
    private final RankManager rankManager;
    private final StatsManager statsManager;

    public GUIManager(RutbePlugin plugin, RankManager rankManager, StatsManager statsManager) {
        this.plugin = plugin;
        this.rankManager = rankManager;
        this.statsManager = statsManager;
    }

    public void openMenu(Player player) {
        String title = ChatColor.translateAlternateColorCodes('&', plugin.getConfig().getString("menu.title", "§8Rütbe Menüsü"));
        int size = plugin.getConfig().getInt("menu.size", 45);
        Inventory inv = Bukkit.createInventory(player, size, title);

        // Filler
        Material fillerMat = Material.getMaterial(plugin.getConfig().getString("menu.filler", "GRAY_STAINED_GLASS_PANE"));
        if (fillerMat == null) fillerMat = Material.GRAY_STAINED_GLASS_PANE;
        ItemStack filler = new ItemStack(fillerMat);
        ItemMeta fm = filler.getItemMeta();
        if (fm != null) {
            fm.setDisplayName(" ");
            filler.setItemMeta(fm);
        }
        for (int i = 0; i < inv.getSize(); i++) inv.setItem(i, filler);

        ConfigurationSection items = plugin.getConfig().getConfigurationSection("menu.items");
        if (items != null) {
            for (String key : items.getKeys(false)) {
                Rank rank = Rank.valueOf(key);
                Material mat = Material.getMaterial(items.getString(key + ".material", "PAPER"));
                int slot = items.getInt(key + ".slot", 0);
                if (mat == null) mat = Material.PAPER;
                inv.setItem(slot, createRankItem(player, rank, mat));
            }
        }

        player.openInventory(inv);
    }

    private ItemStack createRankItem(Player player, Rank rank, Material material) {
        RankDefinition def = rankManager.getDefinition(rank);
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
            meta.setDisplayName(def != null ? def.getDisplayName() : ChatColor.GOLD + rank.name());

            int kills = statsManager.getKills(player.getUniqueId());
            double money = plugin.getEconomy().getBalance(player);
            long hours = statsManager.getPlayTimeHours(player.getUniqueId());

            List<String> lore = new ArrayList<>();
            lore.add(" ");
            lore.add(colorProgress("Öldürme", kills, def != null ? def.getRequiredKills() : 0));
            lore.add(colorProgress("Para", (int) money, def != null ? (int) def.getRequiredMoney() : 0));
            lore.add(colorProgress("Oyun Süresi (saat)", (int) hours, def != null ? (int) def.getRequiredHours() : 0));
            lore.add(" ");
            boolean can = def != null && kills >= def.getRequiredKills() && money >= def.getRequiredMoney() && hours >= def.getRequiredHours();
            lore.add(can ? "§aTıklayarak terfi al" : "§cGereksinimler karşılanmıyor");
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    private String colorProgress(String label, int current, int required) {
        String color = current >= required ? "§a" : "§c";
        return color + label + ": " + current + "/" + required;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        HumanEntity who = e.getWhoClicked();
        if (!(who instanceof Player)) return;
        Inventory inv = e.getInventory();
        String title = plugin.getConfig().getString("menu.title", "§8Rütbe Menüsü");
        if (!e.getView().getTitle().equals(title)) return;
        e.setCancelled(true);

        ItemStack current = e.getCurrentItem();
        if (current == null || current.getType() == Material.AIR) return;

        // Determine clicked rank by matching slot from config
        ConfigurationSection items = plugin.getConfig().getConfigurationSection("menu.items");
        if (items == null) return;
        int clicked = e.getRawSlot();
        for (String key : items.getKeys(false)) {
            int slot = items.getInt(key + ".slot", -1);
            if (slot == clicked) {
                Rank rank = Rank.valueOf(key);
                handlePromotion((Player) who, rank);
                break;
            }
        }
    }

    private void handlePromotion(Player player, Rank target) {
        RankDefinition def = rankManager.getDefinition(target);
        if (def == null) return;
        Economy econ = plugin.getEconomy();

        int kills = statsManager.getKills(player.getUniqueId());
        double money = econ.getBalance(player);
        long hours = statsManager.getPlayTimeHours(player.getUniqueId());

        if (kills < def.getRequiredKills() || money < def.getRequiredMoney() || hours < def.getRequiredHours()) {
            player.sendMessage("§cGereksinimler karşılanmıyor!");
            return;
        }

        // Withdraw money
        if (def.getRequiredMoney() > 0) {
            econ.withdrawPlayer(player, def.getRequiredMoney());
        }

        // Give group via Vault perms
        rankManager.promote(player, target);
        player.sendMessage("§aBaşarıyla " + def.getDisplayName() + " rütbesine terfi ettiniz!");
        player.closeInventory();
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        // optional: could clean up, not needed yet
    }
}
