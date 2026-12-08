package com.kiro.hardcore.listener;

import com.kiro.hardcore.KiroHardcoreCore;
import com.kiro.hardcore.model.DeathbanRecord;
import com.kiro.hardcore.util.TextUtil;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public class PlayerLifecycleListener implements Listener {

    private final KiroHardcoreCore plugin;

    public PlayerLifecycleListener(KiroHardcoreCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        DeathbanRecord activeBan = plugin.getDeathbanManager().getActiveBan(event.getUniqueId());
        if (activeBan != null) {
            event.disallow(
                    AsyncPlayerPreLoginEvent.Result.KICK_BANNED,
                    plugin.getDeathbanManager().buildKickScreen(activeBan)
            );
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        plugin.getRankManager().enforceCreativeRestriction(player);
        if (!plugin.getRankManager().isDeathbanExempt(player) && player.getGameMode() == GameMode.SPECTATOR) {
            player.setGameMode(GameMode.SURVIVAL);
        }

        if (!plugin.getRankManager().isStaff(player)
                && !plugin.getWorldManager().isWorldOpen(player.getWorld().getName())) {
            player.teleport(plugin.getSpawnManager().getSpawnLocation());
            player.sendMessage(TextUtil.prefixed("&cتم نقلك إلى السبون لأن العالم الذي كنت فيه مغلق حالياً."));
        }

        plugin.getRankManager().applyTabName(player);
        plugin.getScoreboardTabManager().setupPlayer(player);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getScoreboardTabManager().removePlayer(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        if (!plugin.getRankManager().isDeathbanExempt(player)) {
            event.setRespawnLocation(plugin.getSpawnManager().getSpawnLocation());
            if (player.getGameMode() == GameMode.SPECTATOR || player.getGameMode() == GameMode.CREATIVE) {
                player.setGameMode(GameMode.SURVIVAL);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onGameModeChange(PlayerGameModeChangeEvent event) {
        Player player = event.getPlayer();
        if (event.getNewGameMode() == GameMode.CREATIVE && !plugin.getRankManager().canUseCreative(player)) {
            event.setCancelled(true);
            player.sendMessage(TextUtil.prefixed("&cممنوع الدخول لوضع الإبداع (Creative)! مسموح فقط لـ OWNER أو OP."));
            if (player.getGameMode() == GameMode.CREATIVE) {
                player.setGameMode(GameMode.SURVIVAL);
            }
        }
    }
}