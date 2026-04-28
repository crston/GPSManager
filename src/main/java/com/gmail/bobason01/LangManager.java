package com.gmail.bobason01;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class LangManager {

    private final JavaPlugin plugin;
    private FileConfiguration langConfig;
    private File langFile;

    public LangManager(JavaPlugin plugin) {
        this.plugin = plugin;
        loadLang();
    }

    public void loadLang() {
        langFile = new File(plugin.getDataFolder(), "lang.yml");
        if (!langFile.exists()) {
            plugin.saveResource("lang.yml", false);
        }
        langConfig = YamlConfiguration.loadConfiguration(langFile);
    }

    public String getMessage(String path) {
        String prefix = langConfig.getString("messages.prefix", "&8[&bGPS&8] &7");
        String message = langConfig.getString("messages." + path, "Missing path " + path);
        return ChatColor.translateAlternateColorCodes('&', prefix + message);
    }
}