package me.zenox.rutbe.gui;

import me.zenox.rutbe.RutbePlugin;
import me.zenox.rutbe.model.Rank;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class MenuListener implements Listener {

    private static final Map<UUID, Long> sessionStart = new HashMap<>();

    public static void openMenu(Player player) {
        Rank current = RutbePlugin.getInstance().getPlayerDataStore().getRank(player.getUniqueId());
        Inventory inv = Bukkit.createInventory(player, 27, ChatColor.DARK_AQUA + "Rütbe Menüsü");

        // Decorative frame
        ItemStack glass = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta gm = glass.getItemMeta();
        gm.setDisplayName(" ");
        glass.setItemMeta(gm);
        for (int i = 0; i < 27; i++) {
            if (i % 9 == 0 || i % 9 == 8 || i < 9 || i >= 18) inv.setItem(i, glass);
        }

        // Rank items in center row
        Rank[] ranks = Rank.values();
        int start = 10; // slots 10, 12, 14, 16
        int step = 2;
        for (int i = 0; i < ranks.length; i++) {
            Rank rank = ranks[i];
            inv.setItem(start + i * step, createRankItem(player, rank, current));
        }

        player.openInventory(inv);
    }

    private static ItemStack createRankItem(Player player, Rank rank, Rank current) {
        int kills = getKillCount(player);
        double money = RutbePlugin.getInstance().getEconomy().getBalance(player);
        long saved = RutbePlugin.getInstance().getPlayerDataStore().getPlaySeconds(player.getUniqueId());
        Long start = sessionStart.get(player.getUniqueId());
        long session = start == null ? 0L : (Instant.now().getEpochSecond() - start);
        long playSec = saved + session;

        boolean owned = current.ordinal() >= rank.ordinal();
        boolean nextUp = current.next() == rank;

        Material material = switch (rank) {
            case SAVASCI -> Material.IRON_SWORD;
            case SOVALYE -> Material.DIAMOND_SWORD;
            case TERMINATOR -> Material.NETHERITE_SWORD;
            case SOUL -> Material.NETHER_STAR;
        };
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        meta.setDisplayName((owned ? ChatColor.GREEN : nextUp ? ChatColor.AQUA : ChatColor.RED) + rank.getDisplayName());
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Gereksinimler:");
        lore.add(formatReq("Öldürme", kills, rank.getRequiredKills()));
        lore.add(formatReq("Para", (int) money, (int) rank.getRequiredMoney()));
        double haveHours = playSec / 3600.0;
        double needHours = rank.getRequiredPlaySeconds() / 3600.0;
        lore.add(formatReqHours("Oyun Süresi (saat)", haveHours, needHours));
        if (owned) {
            lore.add(ChatColor.GREEN + "Sahipsiniz");
        } else if (nextUp) {
            lore.add(ChatColor.YELLOW + "Yükseltmek için tıklayın");
        } else {
            lore.add(ChatColor.RED + "Önce önceki rütbeleri alın");
        }
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private static String formatReq(String label, int have, int need) {
        ChatColor color = have >= need ? ChatColor.GREEN : ChatColor.RED;
        return color + label + ChatColor.GRAY + ": " + have + "/" + need;
    }

    private static String formatReqHours(String label, double have, double need) {
        ChatColor color = have + 1e-6 >= need ? ChatColor.GREEN : ChatColor.RED;
        return color + label + ChatColor.GRAY + ": " + String.format("%.1f/%.0f", have, need);
    }

    private static int getKillCount(Player player) {
        return player.getStatistic(Statistic.PLAYER_KILLS);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        sessionStart.put(e.getPlayer().getUniqueId(), Instant.now().getEpochSecond());
        // Ensure defaults
        RutbePlugin.getInstance().getPlayerDataStore().getRank(e.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        UUID id = e.getPlayer().getUniqueId();
        Long start = sessionStart.remove(id);
        if (start != null) {
            long session = Instant.now().getEpochSecond() - start;
            RutbePlugin.getInstance().getPlayerDataStore().addSessionPlaytime(id, session);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        // persist playtime on close too
        if (e.getPlayer() instanceof Player p) {
            UUID id = p.getUniqueId();
            Long start = sessionStart.get(id);
            if (start != null) {
                long session = Instant.now().getEpochSecond() - start;
                RutbePlugin.getInstance().getPlayerDataStore().addSessionPlaytime(id, session);
                sessionStart.put(id, Instant.now().getEpochSecond());
            }
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player player)) return;
        String title = e.getView().getTitle();
        if (title == null) return;
        if (!"Rütbe Menüsü".equals(ChatColor.stripColor(title))) return;
        e.setCancelled(true);
        if (e.getCurrentItem() == null) return;

        Rank[] ranks = Rank.values();
        int slot = e.getSlot();
        int index = switch (slot) {
            case 10 -> 0;
            case 12 -> 1;
            case 14 -> 2;
            case 16 -> 3;
            default -> -1;
        };
        if (index == -1) return;

        Rank clicked = ranks[index];
        Rank current = RutbePlugin.getInstance().getPlayerDataStore().getRank(player.getUniqueId());
        if (current.next() != clicked) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            player.sendMessage(ChatColor.RED + "Bu rütbeye yükselmek için sırayla ilerlemelisiniz.");
            return;
        }

        // Check requirements
        int kills = getKillCount(player);
        double money = RutbePlugin.getInstance().getEconomy().getBalance(player);
        long saved = RutbePlugin.getInstance().getPlayerDataStore().getPlaySeconds(player.getUniqueId());
        Long start = sessionStart.get(player.getUniqueId());
        long session = start == null ? 0L : (Instant.now().getEpochSecond() - start);
        long playSec = saved + session;

        if (kills < clicked.getRequiredKills() || money < clicked.getRequiredMoney() || playSec < clicked.getRequiredPlaySeconds()) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            player.sendMessage(ChatColor.RED + "Gereksinimleri karşılamıyorsunuz.");
            return;
        }

        // Withdraw money and grant rank
        RutbePlugin.getInstance().getEconomy().withdrawPlayer(player, clicked.getRequiredMoney());
        RutbePlugin.getInstance().getPlayerDataStore().setRank(player.getUniqueId(), clicked);
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1.2f);
        player.sendMessage(ChatColor.GREEN + "Tebrikler! " + clicked.getDisplayName() + " rütbesine yükseldiniz!");
        openMenu(player);
    }
}
