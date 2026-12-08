package com.kiro.hardcore.manager;

import com.kiro.hardcore.KiroHardcoreCore;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;

public class SpawnManager {

    private final KiroHardcoreCore plugin;

    public SpawnManager(KiroHardcoreCore plugin) {
        this.plugin = plugin;
    }

    public Location getSpawnLocation() {
        FileConfiguration cfg = plugin.getConfig();
        boolean configured = cfg.getBoolean("spawn.configured", false);
        String worldName = cfg.getString("spawn.world", "world");
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            world = Bukkit.getWorlds().get(0);
        }
        if (!configured) {
            return world.getSpawnLocation().clone().add(0.5, 0.0, 0.5);
        }
        double x = cfg.getDouble("spawn.x", 0.5);
        double y = cfg.getDouble("spawn.y", 80.0);
        double z = cfg.getDouble("spawn.z", 0.5);
        float yaw = (float) cfg.getDouble("spawn.yaw", 0.0);
        float pitch = (float) cfg.getDouble("spawn.pitch", 0.0);
        return new Location(world, x, y, z, yaw, pitch);
    }

    public void setSpawnLocation(Location loc) {
        FileConfiguration cfg = plugin.getConfig();
        cfg.set("spawn.configured", true);
        cfg.set("spawn.world", loc.getWorld().getName());
        cfg.set("spawn.x", loc.getX());
        cfg.set("spawn.y", loc.getY());
        cfg.set("spawn.z", loc.getZ());
        cfg.set("spawn.yaw", (double) loc.getYaw());
        cfg.set("spawn.pitch", (double) loc.getPitch());
        plugin.saveConfig();

        loc.getWorld().setSpawnLocation(loc);
    }

    public int getRadius() {
        return Math.max(0, plugin.getConfig().getInt("spawn.radius", 50));
    }

    public void setRadius(int radius) {
        int clamped = Math.max(0, Math.min(1000, radius));
        plugin.getConfig().set("spawn.radius", clamped);
        plugin.saveConfig();
    }

    public void adjustRadius(int delta) {
        setRadius(getRadius() + delta);
    }

    public boolean isInSpawn(Location loc) {
        if (loc == null || loc.getWorld() == null) {
            return false;
        }
        int radius = getRadius();
        if (radius <= 0) {
            return false;
        }
        Location spawn = getSpawnLocation();
        if (spawn.getWorld() == null || !spawn.getWorld().equals(loc.getWorld())) {
            return false;
        }
        double dx = Math.abs(loc.getX() - spawn.getX());
        double dz = Math.abs(loc.getZ() - spawn.getZ());
        return dx <= radius && dz <= radius;
    }
}