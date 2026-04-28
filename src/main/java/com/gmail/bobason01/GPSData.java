package com.gmail.bobason01;

import org.bukkit.Location;
import org.bukkit.entity.ItemDisplay;

import java.util.UUID;

public class GPSData {
    private final UUID playerId;
    private final Location target;
    private final ItemDisplay display;

    public GPSData(UUID playerId, Location target, ItemDisplay display) {
        this.playerId = playerId;
        this.target = target;
        this.display = display;
    }

    public UUID getPlayerId() { return playerId; }
    public Location getTarget() { return target; }
    public ItemDisplay getDisplay() { return display; }
}