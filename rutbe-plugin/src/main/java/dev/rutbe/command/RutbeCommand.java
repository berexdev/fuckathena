package dev.rutbe.command;

import dev.rutbe.data.PlayerData;
import dev.rutbe.data.PlayerDataStore;
import dev.rutbe.gui.RankMenu;
import dev.rutbe.rank.RankManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class RutbeCommand implements CommandExecutor {

    private final PlayerDataStore store;
    private final RankManager rankManager;

    public RutbeCommand(PlayerDataStore store, RankManager rankManager) {
        this.store = store;
        this.rankManager = rankManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Bu komut sadece oyuncular için.");
            return true;
        }
        Player p = (Player) sender;
        PlayerData data = store.get(p.getUniqueId());
        p.openInventory(RankMenu.createMenu(p, data, rankManager));
        return true;
    }
}
