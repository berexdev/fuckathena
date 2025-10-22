package dev.rutbe.gui;

import dev.rutbe.RutbePlugin;
import dev.rutbe.data.PlayerData;
import dev.rutbe.data.PlayerDataStore;
import dev.rutbe.rank.Rank;
import dev.rutbe.rank.RankManager;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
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

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RankMenu {

    public static Inventory createMenu(Player player, PlayerData data, RankManager rankManager) {
        RutbePlugin plugin = RutbePlugin.getInstance();
        String title = plugin.getConfig().getString("menu.title", "Rütbe Menüsü");
        int size = plugin.getConfig().getInt("menu.size", 27);
        Material glass = Material.matchMaterial(plugin.getConfig().getString("menu.glass-color", "BLACK_STAINED_GLASS_PANE"));
        if (glass == null) glass = Material.BLACK_STAINED_GLASS_PANE;

        Inventory inv = Bukkit.createInventory(null, size, title);

        // background
        ItemStack filler = new ItemStack(glass);
        ItemMeta fm = filler.getItemMeta();
        fm.setDisplayName(" ");
        filler.setItemMeta(fm);
        for (int i = 0; i < size; i++) inv.setItem(i, filler);

        // ranks placement centered
        List<Rank> ranks = rankManager.getRanksInOrder();
        int start = (size / 2) - (ranks.size() * 2);
        if (start < 1) start = 1;

        for (int i = 0; i < ranks.size(); i++) {
            Rank rank = ranks.get(i);
            inv.setItem(start + i * 2, createRankItem(player, data, rank));
        }

        return inv;
    }

    private static ItemStack createRankItem(Player player, PlayerData data, Rank rank) {
        RutbePlugin plugin = RutbePlugin.getInstance();
        Economy eco = plugin.getEconomy();
        String current = data.getCurrentRankId();
        boolean isCurrent = current != null && current.equalsIgnoreCase(rank.getId());

        int kills = data.getKills();
        double money = eco != null ? eco.getBalance(player) : 0.0;
        long hours = Math.max(0, data.getPlaytimeMillis() / (1000L * 60 * 60));

        double pk = progress(kills, rank.getRequiredKills());
        double pm = progress(money, rank.getRequiredMoney());
        double ph = progress(hours, rank.getRequiredHours());

        ItemStack item = new ItemStack(rank.getIcon());
        ItemMeta meta = item.getItemMeta();
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        meta.setDisplayName(rank.getDisplayName());

        List<String> lore = new ArrayList<>();
        lore.add("§7Gereksinimler:");
        lore.add(barLine("Öldürme", kills, rank.getRequiredKills(), pk));
        lore.add(barLine("Para", (int) money, (int) rank.getRequiredMoney(), pm));
        lore.add(barLine("Oyun Süresi (saat)", (int) hours, rank.getRequiredHours(), ph));
        lore.add(" ");
        if (isCurrent) {
            lore.add("§eMevcut rütbeniz");
        } else {
            boolean eligible = pk >= 1.0 && pm >= 1.0 && ph >= 1.0;
            if (eligible) {
                lore.add("§aTıklayarak yükselt!");
            } else {
                lore.add("§cGereksinimleri tamamlayın");
            }
        }
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private static String barLine(String name, int current, int required, double progress) {
        return "§f" + name + ": " + current + "/" + required + " " + progressBar(progress);
    }

    private static String progressBar(double p) {
        int total = 10;
        int filled = (int) Math.round(Math.max(0, Math.min(1, p)) * total);
        StringBuilder sb = new StringBuilder("§8[");
        for (int i = 0; i < total; i++) {
            if (i < filled) sb.append("§a▰"); else sb.append("§7▱");
        }
        sb.append("§8]");
        return sb.toString();
    }

    private static double progress(double have, double need) {
        if (need <= 0) return 1.0;
        return have / need;
    }

    public static class MenuListener implements Listener {
        private final RutbePlugin plugin;
        private final PlayerDataStore store;
        private final RankManager rankManager;

        public MenuListener(RutbePlugin plugin, PlayerDataStore store, RankManager rankManager) {
            this.plugin = plugin;
            this.store = store;
            this.rankManager = rankManager;
        }

        @EventHandler
        public void onClick(InventoryClickEvent e) {
            HumanEntity who = e.getWhoClicked();
            if (!(who instanceof Player)) return;
            String title = plugin.getConfig().getString("menu.title", "Rütbe Menüsü");
            if (e.getView().getTitle() == null || !e.getView().getTitle().equals(title)) return;
            e.setCancelled(true);

            int slot = e.getRawSlot();
            if (slot < 0 || slot >= e.getInventory().getSize()) return;

            Player p = (Player) who;
            PlayerData data = store.get(p.getUniqueId());

            // Determine which rank was clicked
            List<Rank> ranks = rankManager.getRanksInOrder();
            int size = e.getInventory().getSize();
            int start = (size / 2) - (ranks.size() * 2);
            if (start < 1) start = 1;
            int index = (slot - start) / 2;
            if (index < 0 || index >= ranks.size()) return;
            if (start + index * 2 != slot) return; // only click on exact item positions

            Rank clicked = ranks.get(index);

            String current = data.getCurrentRankId();
            boolean isCurrent = current != null && current.equalsIgnoreCase(clicked.getId());
            if (isCurrent) {
                p.sendMessage("§eZaten bu rütbedesiniz.");
                p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1f, 0.8f);
                return;
            }

            Economy eco = plugin.getEconomy();
            int kills = data.getKills();
            double money = eco != null ? eco.getBalance(p) : 0.0;
            long hours = Math.max(0, data.getPlaytimeMillis() / (1000L * 60 * 60));

            boolean eligible = kills >= clicked.getRequiredKills()
                    && money >= clicked.getRequiredMoney()
                    && hours >= clicked.getRequiredHours();

            if (!eligible) {
                p.sendMessage("§cGereksinimleri karşılamıyorsunuz!");
                p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1f, 0.6f);
                return;
            }

            // Ensure upgrade order: can only buy next rank relative to current
            Rank next = rankManager.getNextRank(current);
            if (next == null || !next.getId().equalsIgnoreCase(clicked.getId())) {
                p.sendMessage("§cSıradaki rütbeye göre yükseltebilirsiniz.");
                p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1f, 0.7f);
                return;
            }

            // Deduct money
            if (eco != null) {
                EconomyResponse r = eco.withdrawPlayer(p, clicked.getRequiredMoney());
                if (!r.transactionSuccess()) {
                    p.sendMessage("§cPara çekilemedi: " + r.errorMessage);
                    return;
                }
            }

            // Apply rank (store only; server owners can hook permissions/groups externally if desired)
            data.setCurrentRankId(clicked.getId());
            store.save();

            p.sendMessage("§aRütbeniz yükseltildi: " + clicked.getDisplayName());
            p.playSound(p.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f);

            // Refresh GUI
            Bukkit.getScheduler().runTask(plugin, () -> {
                Inventory newInv = createMenu(p, data, rankManager);
                p.openInventory(newInv);
            });
        }

        @EventHandler
        public void onClose(InventoryCloseEvent e) {
            String title = plugin.getConfig().getString("menu.title", "Rütbe Menüsü");
            if (e.getView().getTitle() == null || !e.getView().getTitle().equals(title)) return;
            // no-op for now
        }
    }
}
