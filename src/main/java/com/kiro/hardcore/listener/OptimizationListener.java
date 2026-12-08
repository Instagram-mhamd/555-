package com.kiro.hardcore.listener;

import com.kiro.hardcore.KiroHardcoreCore;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemMergeEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.inventory.ItemStack;

public class OptimizationListener implements Listener {

    private final KiroHardcoreCore plugin;

    public OptimizationListener(KiroHardcoreCore plugin) {
        this.plugin = plugin;
    }

    public static void startSilentClearLagTask(KiroHardcoreCore plugin) {
        long seconds = Math.max(30L, plugin.getConfig().getLong("optimization.clearlag-interval-seconds", 300L));
        long ticks = seconds * 20L;

        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (World world : Bukkit.getWorlds()) {
                for (Item droppedItem : world.getEntitiesByClass(Item.class)) {
                    droppedItem.remove();
                }
            }
        }, ticks, ticks);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onItemSpawn(ItemSpawnEvent event) {
        Item spawned = event.getEntity();
        spawned.setCustomNameVisible(false);
        spawned.customName(null);

        double radius = plugin.getConfig().getDouble("optimization.item-stack-radius", 5.0);
        ItemStack spawnedStack = spawned.getItemStack();

        for (Entity nearby : spawned.getNearbyEntities(radius, radius, radius)) {
            if (!(nearby instanceof Item target) || target.equals(spawned) || !target.isValid() || target.isDead()) {
                continue;
            }
            ItemStack targetStack = target.getItemStack();
            if (!targetStack.isSimilar(spawnedStack)) {
                continue;
            }

            int max = targetStack.getMaxStackSize();
            if (targetStack.getAmount() >= max) {
                continue;
            }

            int space = max - targetStack.getAmount();
            int transfer = Math.min(space, spawnedStack.getAmount());

            targetStack.setAmount(targetStack.getAmount() + transfer);
            target.setItemStack(targetStack);
            target.setCustomNameVisible(false);
            target.customName(null);

            int remaining = spawnedStack.getAmount() - transfer;
            if (remaining <= 0) {
                event.setCancelled(true);
                return;
            }
            spawnedStack.setAmount(remaining);
            spawned.setItemStack(spawnedStack);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onItemMerge(ItemMergeEvent event) {
        Item target = event.getTarget();
        target.setCustomNameVisible(false);
        target.customName(null);
    }
}