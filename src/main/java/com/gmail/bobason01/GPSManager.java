package com.gmail.bobason01;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class GPSManager extends JavaPlugin implements Listener {

    private ConfigManager configManager;
    private LangManager langManager;
    private GPSController gpsController;

    @Override
    public void onEnable() {
        configManager = new ConfigManager(this);
        langManager = new LangManager(this);
        gpsController = new GPSController(this);

        GPSCommand gpsCommand = new GPSCommand(this);
        getCommand("gps").setExecutor(gpsCommand);
        getCommand("gps").setTabCompleter(gpsCommand);

        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        if (gpsController != null) {
            gpsController.clearAll();
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        gpsController.stopGPS(event.getPlayer());
    }

    public ConfigManager getConfigManager() { return configManager; }
    public LangManager getLangManager() { return langManager; }
    public GPSController getGpsController() { return gpsController; }
}