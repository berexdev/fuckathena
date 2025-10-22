package com.rankSystem.gui;

import com.rankSystem.RankSystemPlugin;
import com.rankSystem.models.PlayerData;
import com.rankSystem.models.Rank;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RankGUI implements Listener {
    private final RankSystemPlugin plugin;
    
    public RankGUI(RankSystemPlugin plugin) {
        this.plugin = plugin;
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }
    
    public void openRankMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, "§0§l◆ §6§lRÜTBE SİSTEMİ §0§l◆");
        
        // Fill with glass panes for modern look
        fillBorders(inv);
        
        // Player info item
        setPlayerInfo(inv, player);
        
        // Rank items
        setRankItems(inv, player);
        
        // Close button
        setCloseButton(inv);
        
        player.openInventory(inv);
        player.playSound(player.getLocation(), Sound.BLOCK_CHEST_OPEN, 0.5f, 1.2f);
    }
    
    private void fillBorders(Inventory inv) {
        ItemStack borderItem = createItem(Material.BLACK_STAINED_GLASS_PANE, "§r", new String[]{});
        
        // Top and bottom rows
        for (int i = 0; i < 9; i++) {
            inv.setItem(i, borderItem);
            inv.setItem(45 + i, borderItem);
        }
        
        // Side borders
        for (int i = 1; i < 5; i++) {
            inv.setItem(i * 9, borderItem);
            inv.setItem(i * 9 + 8, borderItem);
        }
        
        // Decorative items
        ItemStack decorItem = createItem(Material.YELLOW_STAINED_GLASS_PANE, "§6§l◆", new String[]{});
        inv.setItem(4, decorItem);
        inv.setItem(49, decorItem);
    }
    
    private void setPlayerInfo(Inventory inv, Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        double balance = plugin.getEconomy().getBalance(player);
        
        List<String> lore = new ArrayList<>();
        lore.add("§7▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
        lore.add("§f");
        lore.add("§7Mevcut Rütbe: " + (data.getCurrentRank() != null ? data.getCurrentRank().getDisplayName() : "§cYok"));
        lore.add("§c⚔ Öldürme: §f" + data.getKills());
        lore.add("§a$ Para: §f" + String.format("%.0f", balance));
        lore.add("§b⏰ Oyun Süresi: §f" + data.getFormattedPlaytime());
        lore.add("§f");
        lore.add("§7▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
        
        ItemStack playerHead = createItem(Material.PLAYER_HEAD, "§6§l" + player.getName(), lore.toArray(new String[0]));
        inv.setItem(13, playerHead);
    }
    
    private void setRankItems(Inventory inv, Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        int[] slots = {20, 21, 22, 23}; // Positions for the 4 ranks
        Rank[] ranks = Rank.values();
        
        for (int i = 0; i < ranks.length; i++) {
            Rank rank = ranks[i];
            boolean hasRank = data.getCurrentRank() != null && 
                            Arrays.asList(Rank.values()).indexOf(data.getCurrentRank()) >= i;
            boolean canPromote = plugin.getRankManager().canPromoteToRank(player, rank);
            
            List<String> lore = new ArrayList<>();
            lore.add("§7▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
            lore.add("§f");
            
            if (hasRank) {
                lore.add("§a✓ Bu rütbeye sahipsin!");
            } else if (canPromote && (data.getCurrentRank() == null || 
                      Arrays.asList(Rank.values()).indexOf(data.getCurrentRank()) < i)) {
                lore.add("§a§l▶ TERFİ EDİLEBİLİR!");
                lore.add("§7Tıkla ve terfi et!");
            } else {
                lore.add("§c✗ Gereksinimler karşılanmadı");
            }
            
            lore.add("§f");
            lore.addAll(Arrays.asList(rank.getDescription()));
            lore.add("§f");
            lore.add(plugin.getRankManager().getRankProgress(player, rank));
            lore.add("§f");
            lore.add("§7▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
            
            ItemStack item = createItem(rank.getIcon(), rank.getDisplayName(), lore.toArray(new String[0]));
            
            // Add enchant effect if player has this rank
            if (hasRank) {
                item.addUnsafeEnchantment(org.bukkit.enchantments.Enchantment.DURABILITY, 1);
                ItemMeta meta = item.getItemMeta();
                meta.addItemFlags(org.bukkit.inventory.ItemFlag.HIDE_ENCHANTS);
                item.setItemMeta(meta);
            }
            
            inv.setItem(slots[i], item);
        }
    }
    
    private void setCloseButton(Inventory inv) {
        ItemStack closeItem = createItem(Material.BARRIER, "§c§lKapat", new String[]{"§7Menüyü kapatmak için tıkla"});
        inv.setItem(40, closeItem);
    }
    
    private ItemStack createItem(Material material, String name, String[] lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        if (lore.length > 0) {
            meta.setLore(Arrays.asList(lore));
        }
        item.setItemMeta(meta);
        return item;
    }
    
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals("§0§l◆ §6§lRÜTBE SİSTEMİ §0§l◆")) {
            return;
        }
        
        event.setCancelled(true);
        
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        
        Player player = (Player) event.getWhoClicked();
        ItemStack clickedItem = event.getCurrentItem();
        
        if (clickedItem == null || clickedItem.getType() == Material.AIR) {
            return;
        }
        
        // Close button
        if (clickedItem.getType() == Material.BARRIER) {
            player.closeInventory();
            player.playSound(player.getLocation(), Sound.BLOCK_CHEST_CLOSE, 0.5f, 1.0f);
            return;
        }
        
        // Check if clicked item is a rank
        for (Rank rank : Rank.values()) {
            if (clickedItem.getType() == rank.getIcon()) {
                PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
                
                // Check if player already has this rank or higher
                if (data.getCurrentRank() != null) {
                    Rank[] ranks = Rank.values();
                    for (int i = 0; i < ranks.length; i++) {
                        if (ranks[i] == data.getCurrentRank()) {
                            for (int j = i; j < ranks.length; j++) {
                                if (ranks[j] == rank) {
                                    player.sendMessage("§cZaten bu rütbeye sahipsin veya daha yüksek bir rütben var!");
                                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.5f, 1.0f);
                                    return;
                                }
                            }
                            break;
                        }
                    }
                }
                
                // Try to promote
                if (plugin.getRankManager().promotePlayer(player, rank)) {
                    player.closeInventory();
                    // Reopen menu to show updated status
                    Bukkit.getScheduler().runTaskLater(plugin, () -> openRankMenu(player), 20L);
                } else {
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.5f, 1.0f);
                    // Refresh the menu to show current status
                    openRankMenu(player);
                }
                break;
            }
        }
    }
}