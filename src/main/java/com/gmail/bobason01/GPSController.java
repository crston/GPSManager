package com.gmail.bobason01;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GPSController {

    private final GPSManager plugin;
    private final Map<UUID, GPSData> activeGps = new HashMap<>();
    private final Map<UUID, BossBar> bossBars = new HashMap<>();

    public GPSController(GPSManager plugin) {
        this.plugin = plugin;
        startTask();
    }

    public void startGPS(Player player, Location target) {
        stopGPS(player);

        Location spawnLoc = player.getLocation();
        spawnLoc.add(0, plugin.getConfigManager().getHeightOffset(), 0);

        ItemDisplay display = player.getWorld().spawn(spawnLoc, ItemDisplay.class, ent -> {
            ent.setItemStack(getGPSItem());
            ent.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.HEAD);
            ent.setVisibleByDefault(false);
        });

        player.showEntity(plugin, display);

        BossBar bossBar = Bukkit.createBossBar("", BarColor.GREEN, BarStyle.SOLID);
        bossBar.addPlayer(player);
        bossBars.put(player.getUniqueId(), bossBar);

        activeGps.put(player.getUniqueId(), new GPSData(player.getUniqueId(), target, display));
    }

    public void stopGPS(Player player) {
        GPSData data = activeGps.remove(player.getUniqueId());
        if (data != null && data.getDisplay() != null) data.getDisplay().remove();

        BossBar bar = bossBars.remove(player.getUniqueId());
        if (bar != null) bar.removeAll();
    }

    public void clearAll() {
        activeGps.values().forEach(d -> { if(d.getDisplay() != null) d.getDisplay().remove(); });
        activeGps.clear();
        bossBars.values().forEach(BossBar::removeAll);
        bossBars.clear();
    }

    private void startTask() {
        final Location pLoc = new Location(null, 0, 0, 0);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (activeGps.isEmpty()) return;

                double offset = plugin.getConfigManager().getHeightOffset();
                activeGps.entrySet().removeIf(entry -> {
                    Player p = Bukkit.getPlayer(entry.getKey());
                    if (p == null) return true;

                    GPSData data = entry.getValue();
                    ItemDisplay display = data.getDisplay();
                    BossBar bar = bossBars.get(p.getUniqueId());

                    p.getLocation(pLoc);
                    Location target = data.getTarget();

                    if (!target.getWorld().equals(pLoc.getWorld())) {
                        if (display != null) display.remove();
                        if (bar != null) bar.removeAll();
                        bossBars.remove(p.getUniqueId());
                        p.sendMessage(plugin.getLangManager().getMessage("gps_wrong_world"));
                        return true;
                    }

                    double distSq = pLoc.distanceSquared(target);
                    double dist = Math.sqrt(distSq);

                    if (bar != null) {
                        bar.setTitle(plugin.getLangManager().getMessage("bossbar_format").replace("%distance%", String.format("%.1f", dist)));
                        bar.setProgress(Math.max(0.0, Math.min(1.0, dist / 100.0)));
                    }

                    if (distSq <= 25.0) {
                        if (display != null) display.remove();
                        if (bar != null) bar.removeAll();
                        bossBars.remove(p.getUniqueId());
                        p.sendMessage(plugin.getLangManager().getMessage("gps_arrived"));
                        return true;
                    }

                    double dx = target.getX() - pLoc.getX();
                    double dy = target.getY() - pLoc.getY();
                    double dz = target.getZ() - pLoc.getZ();

                    pLoc.add(0, offset, 0);
                    pLoc.setYaw((float) Math.toDegrees(Math.atan2(-dx, dz)));
                    pLoc.setPitch((float) Math.toDegrees(Math.atan2(-dy, Math.sqrt(dx * dx + dz * dz))));

                    if (display != null) display.teleport(pLoc);
                    return false;
                });
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }

    private ItemStack getGPSItem() {
        if (plugin.getConfigManager().isUseResourcePack()) {
            Material mat = Material.matchMaterial(plugin.getConfigManager().getCustomModelMaterial());
            ItemStack item = new ItemStack(mat == null ? Material.FEATHER : mat);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setCustomModelData(plugin.getConfigManager().getCustomModelData());
                item.setItemMeta(meta);
            }
            return item;
        }
        return new ItemStack(Material.QUARTZ_BLOCK);
    }
}