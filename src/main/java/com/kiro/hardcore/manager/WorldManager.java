package com.kiro.hardcore.manager;

import com.kiro.hardcore.KiroHardcoreCore;

import java.util.List;

public class WorldManager {

    public static final List<String> MANAGED_WORLDS = List.of("world", "world_nether", "world_the_end");

    private final KiroHardcoreCore plugin;

    public WorldManager(KiroHardcoreCore plugin) {
        this.plugin = plugin;
    }

    public boolean isWorldOpen(String worldName) {
        return plugin.getConfig().getBoolean("worlds." + worldName, true);
    }

    public void setWorldOpen(String worldName, boolean open) {
        plugin.getConfig().set("worlds." + worldName, open);
        plugin.saveConfig();
    }

    public boolean toggleWorld(String worldName) {
        boolean nextState = !isWorldOpen(worldName);
        setWorldOpen(worldName, nextState);
        return nextState;
    }

    public String getWorldDisplayName(String worldName) {
        return switch (worldName) {
            case "world" -> "&aOverworld &7(world)";
            case "world_nether" -> "&cNether &7(world_nether)";
            case "world_the_end" -> "&5The End &7(world_the_end)";
            default -> "&f" + worldName;
        };
    }
}