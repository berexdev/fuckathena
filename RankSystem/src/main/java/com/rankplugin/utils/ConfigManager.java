package com.rankplugin.utils;

import com.rankplugin.RankPlugin;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

public class ConfigManager {
    
    private final RankPlugin plugin;
    private final FileConfiguration config;
    
    public ConfigManager(RankPlugin plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
    }
    
    public String getMessage(String path) {
        String message = config.getString("language." + path, path);
        return ChatColor.translateAlternateColorCodes('&', message);
    }
    
    public String getMessage(String path, String... replacements) {
        String message = getMessage(path);
        
        if (replacements.length % 2 == 0) {
            for (int i = 0; i < replacements.length; i += 2) {
                message = message.replace(replacements[i], replacements[i + 1]);
            }
        }
        
        return message;
    }
    
    public void reload() {
        plugin.reloadConfig();
    }
}