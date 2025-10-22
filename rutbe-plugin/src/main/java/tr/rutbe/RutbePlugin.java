package tr.rutbe;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import tr.rutbe.command.RutbeCommand;
import tr.rutbe.gui.RankMenu;
import tr.rutbe.service.HookService;
import tr.rutbe.service.RankService;
import tr.rutbe.service.StatsService;

public class RutbePlugin extends JavaPlugin implements Listener {
    private StatsService statsService;
    private HookService hookService;
    private RankService rankService;
    private RankMenu rankMenu;

    @Override
    public void onEnable() {
        this.statsService = new StatsService();
        this.hookService = new HookService();
        this.hookService.setupEconomy();
        this.hookService.setupLuckPerms();
        this.rankService = new RankService(hookService, statsService);
        this.rankMenu = new RankMenu(rankService);

        Bukkit.getPluginManager().registerEvents(this, this);
        Bukkit.getPluginManager().registerEvents(rankMenu, this);

        if (getCommand("rütbe") != null) {
            getCommand("rütbe").setExecutor(new RutbeCommand(rankMenu));
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        statsService.handleJoin(e.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        statsService.handleQuit(e.getPlayer());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        if (e.getEntity().getKiller() != null) {
            statsService.addKill(e.getEntity().getKiller());
        }
    }
}
