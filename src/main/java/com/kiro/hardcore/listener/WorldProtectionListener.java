package com.kiro.hardcore.listener;

import com.kiro.hardcore.KiroHardcoreCore;
import com.kiro.hardcore.util.TextUtil;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.Iterator;

public class WorldProtectionListener implements Listener {

    private final KiroHardcoreCore plugin;

    public WorldProtectionListener(KiroHardcoreCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPortal(PlayerPortalEvent event) {
        Player player = event.getPlayer();
        if (plugin.getRankManager().isStaff(player)) {
            return;
        }
        Location to = event.getTo();
        if (to != null && to.getWorld() != null && !plugin.getWorldManager().isWorldOpen(to.getWorld().getName())) {
            event.setCancelled(true);
            player.sendMessage(TextUtil.prefixed("&cهذا العالم مغلق حالياً من قبل الإدارة!"));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        Player player = event.getPlayer();
        if (plugin.getRankManager().isStaff(player)) {
            return;
        }
        Location to = event.getTo();
        if (to != null && to.getWorld() != null) {
            World fromWorld = event.getFrom().getWorld();
            World toWorld = to.getWorld();
            if (!toWorld.equals(fromWorld) && !plugin.getWorldManager().isWorldOpen(toWorld.getName())) {
                event.setCancelled(true);
                player.sendMessage(TextUtil.prefixed("&cلا يمكنك دخول هذا العالم لأنه مغلق حالياً!"));
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (plugin.getSpawnManager().isInSpawn(event.getBlock().getLocation())
                && !plugin.getRankManager().canUseCreative(event.getPlayer())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(TextUtil.prefixed("&cمنطقة السبون محمية من التكسير!"));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (plugin.getSpawnManager().isInSpawn(event.getBlock().getLocation())
                && !plugin.getRankManager().canUseCreative(event.getPlayer())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(TextUtil.prefixed("&cمنطقة السبون محمية من البناء!"));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBucketEmpty(PlayerBucketEmptyEvent event) {
        if (plugin.getSpawnManager().isInSpawn(event.getBlock().getLocation())
                && !plugin.getRankManager().canUseCreative(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBucketFill(PlayerBucketFillEvent event) {
        if (plugin.getSpawnManager().isInSpawn(event.getBlock().getLocation())
                && !plugin.getRankManager().canUseCreative(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onHangingBreak(HangingBreakByEntityEvent event) {
        if (!plugin.getSpawnManager().isInSpawn(event.getEntity().getLocation())) {
            return;
        }
        if (event.getRemover() instanceof Player player && plugin.getRankManager().canUseCreative(player)) {
            return;
        }
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCropTrample(PlayerInteractEvent event) {
        if (event.getAction() == Action.PHYSICAL && event.getClickedBlock() != null) {
            if (plugin.getSpawnManager().isInSpawn(event.getClickedBlock().getLocation())) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player victim && plugin.getSpawnManager().isInSpawn(victim.getLocation())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        Entity victim = event.getEntity();
        Entity damager = event.getDamager();

        if (plugin.getSpawnManager().isInSpawn(victim.getLocation())
                || plugin.getSpawnManager().isInSpawn(damager.getLocation())) {
            if (victim instanceof Player) {
                event.setCancelled(true);
                Player attacker = resolvePlayerAttacker(damager);
                if (attacker != null) {
                    attacker.sendMessage(TextUtil.prefixed("&cالقتال (PvP) معطل داخل منطقة السبون!"));
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        if (plugin.getSpawnManager().isInSpawn(event.getLocation())) {
            event.blockList().clear();
            event.setCancelled(true);
            return;
        }
        Iterator<Block> iterator = event.blockList().iterator();
        while (iterator.hasNext()) {
            if (plugin.getSpawnManager().isInSpawn(iterator.next().getLocation())) {
                iterator.remove();
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        if (plugin.getSpawnManager().isInSpawn(event.getBlock().getLocation())) {
            event.blockList().clear();
            event.setCancelled(true);
            return;
        }
        Iterator<Block> iterator = event.blockList().iterator();
        while (iterator.hasNext()) {
            if (plugin.getSpawnManager().isInSpawn(iterator.next().getLocation())) {
                iterator.remove();
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        if (plugin.getSpawnManager().isInSpawn(event.getLocation())) {
            event.setCancelled(true);
        }
    }

    private Player resolvePlayerAttacker(Entity damager) {
        if (damager instanceof Player p) {
            return p;
        }
        if (damager instanceof Projectile proj && proj.getShooter() instanceof Player p) {
            return p;
        }
        return null;
    }
}