package com.gmail.bobason01;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class ConfigManager {

    private final JavaPlugin plugin;
    private boolean useResourcePack;
    private String customModelMaterial;
    private int customModelData;
    private double heightOffset;
    private final Map<String, Location> savedLocations = new HashMap<>();

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig();
        loadConfig();
    }

    public void loadConfig() {
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();

        useResourcePack = config.getBoolean("settings.use-resource-pack", false);
        customModelMaterial = config.getString("settings.item.material", "FEATHER");
        customModelData = config.getInt("settings.item.custom-model-data", 100);
        heightOffset = config.getDouble("settings.height-offset", 2.5);

        savedLocations.clear();
        ConfigurationSection section = config.getConfigurationSection("locations");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                String worldName = section.getString(key + ".world");
                if (worldName == null) continue;
                World world = Bukkit.getWorld(worldName);
                if (world != null) {
                    savedLocations.put(key, new Location(world, section.getDouble(key + ".x"), section.getDouble(key + ".y"), section.getDouble(key + ".z")));
                }
            }
        }
    }

    public void saveLocation(String name, Location loc) {
        savedLocations.put(name, loc.clone());
        FileConfiguration config = plugin.getConfig();
        config.set("locations." + name + ".world", loc.getWorld().getName());
        config.set("locations." + name + ".x", loc.getX());
        config.set("locations." + name + ".y", loc.getY());
        config.set("locations." + name + ".z", loc.getZ());
        plugin.saveConfig();
    }

    public void removeLocation(String name) {
        savedLocations.remove(name);
        plugin.getConfig().set("locations." + name, null);
        plugin.saveConfig();
    }

    public Location getLocation(String name) { return savedLocations.get(name); }
    public Set<String> getLocationNames() { return savedLocations.keySet(); }
    public boolean isUseResourcePack() { return useResourcePack; }
    public String getCustomModelMaterial() { return customModelMaterial; }
    public int getCustomModelData() { return customModelData; }
    public double getHeightOffset() { return heightOffset; }
}