package tr.rutbe.service;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.Node;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.util.Optional;

public class HookService {
    private Economy economy; // Vault
    private LuckPerms luckPerms; // optional

    public void setupEconomy() {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) return;
        RegisteredServiceProvider<Economy> rsp = Bukkit.getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp != null) economy = rsp.getProvider();
    }

    public void setupLuckPerms() {
        try {
            luckPerms = LuckPermsProvider.get();
        } catch (IllegalStateException ignored) {
            luckPerms = null;
        }
    }

    public boolean hasEconomy() {
        return economy != null;
    }

    public double getBalance(OfflinePlayer player) {
        if (economy == null) return 0.0;
        return economy.getBalance(player);
    }

    public boolean withdraw(OfflinePlayer player, double amount) {
        if (economy == null) return false;
        return economy.withdrawPlayer(player, amount).transactionSuccess();
    }

    public void addGroup(OfflinePlayer player, String group) {
        if (luckPerms == null) return;
        User user = luckPerms.getUserManager().getUser(player.getUniqueId());
        if (user == null) return;
        user.data().add(Node.builder("group." + group.toLowerCase()).build());
        luckPerms.getUserManager().saveUser(user);
    }

    public Optional<String> getPrimaryGroup(OfflinePlayer player) {
        if (luckPerms == null) return Optional.empty();
        User user = luckPerms.getUserManager().getUser(player.getUniqueId());
        if (user == null) return Optional.empty();
        return Optional.ofNullable(user.getPrimaryGroup());
    }
}
