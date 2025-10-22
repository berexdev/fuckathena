package tr.rutbe.gui;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import tr.rutbe.model.Rank;
import tr.rutbe.service.RankService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RankMenu implements Listener {
    private final RankService rankService;

    public RankMenu(RankService rankService) {
        this.rankService = rankService;
    }

    public void open(Player player) {
        Inventory inv = Bukkit.createInventory(player, 9 * 3, ChatColor.DARK_AQUA + "Rütbe Menüsü");

        // Decorative glass
        ItemStack glass = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta gm = glass.getItemMeta();
        gm.setDisplayName(" ");
        glass.setItemMeta(gm);
        for (int i = 0; i < inv.getSize(); i++) inv.setItem(i, glass);

        // Place rank items
        inv.setItem(10, createRankItem(player, Rank.SAVASCI));
        inv.setItem(12, createRankItem(player, Rank.SOVALYE));
        inv.setItem(14, createRankItem(player, Rank.TERMINATOR));
        inv.setItem(16, createRankItem(player, Rank.SOUL));

        player.openInventory(inv);
    }

    private ItemStack createRankItem(Player player, Rank rank) {
        ItemStack item = new ItemStack(suggestMaterial(rank));
        ItemMeta meta = item.getItemMeta();
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        boolean can = rankService.canPurchase(player, rank);
        meta.setDisplayName((can ? ChatColor.GREEN : ChatColor.RED) + rank.getDisplayName());
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Gereksinimler:");
        lore.add(ChatColor.YELLOW + "Öldürme: " + ChatColor.WHITE + rank.getRequiredKills());
        lore.add(ChatColor.YELLOW + "Para: " + ChatColor.WHITE + String.format("%.0f", rank.getRequiredMoney()));
        lore.add(ChatColor.YELLOW + "Oyun Süresi: " + ChatColor.WHITE + rank.getRequiredHours() + " saat");
        lore.add(" ");
        lore.add(can ? ChatColor.GREEN + "Tıklayarak satın al" : ChatColor.RED + "Gereksinimler karşılanmıyor");
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private Material suggestMaterial(Rank rank) {
        return switch (rank) {
            case SAVASCI -> Material.IRON_SWORD;
            case SOVALYE -> Material.DIAMOND_SWORD;
            case TERMINATOR -> Material.NETHERITE_SWORD;
            case SOUL -> Material.NETHER_STAR;
        };
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player player)) return;
        if (e.getView().getTitle() == null) return;
        if (!ChatColor.stripColor(e.getView().getTitle()).equals("Rütbe Menüsü")) return;
        e.setCancelled(true);
        if (e.getCurrentItem() == null) return;

        Rank rank = switch (e.getRawSlot()) {
            case 10 -> Rank.SAVASCI;
            case 12 -> Rank.SOVALYE;
            case 14 -> Rank.TERMINATOR;
            case 16 -> Rank.SOUL;
            default -> null;
        };
        if (rank == null) return;

        boolean success = rankService.purchase(player, rank);
        if (success) {
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.3f);
            player.sendMessage(ChatColor.GREEN + rank.getDisplayName() + ChatColor.GRAY + " rütbesi satın alındı!");
            player.closeInventory();
        } else {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            player.sendMessage(ChatColor.RED + "Gereksinimleri karşılamıyorsun veya paran yetersiz!");
            // refresh item states
            Bukkit.getScheduler().runTaskLater(Bukkit.getPluginManager().getPlugin("RutbePlugin"), () -> open(player), 1L);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        // no-op; could clean state if needed
    }
}
