package tr.rutbe.command;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import tr.rutbe.gui.RankMenu;

public class RutbeCommand implements CommandExecutor {
    private final RankMenu menu;

    public RutbeCommand(RankMenu menu) {
        this.menu = menu;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Bu komut sadece oyuncular içindir.");
            return true;
        }
        menu.open(player);
        return true;
    }
}
