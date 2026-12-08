package com.kiro.hardcore.listener;

import com.kiro.hardcore.KiroHardcoreCore;
import com.kiro.hardcore.model.DeathbanRecord;
import com.kiro.hardcore.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

public class DeathListener implements Listener {

    private final KiroHardcoreCore plugin;

    public DeathListener(KiroHardcoreCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        event.deathMessage(null);

        String causeLabel = resolveCauseLabel(victim, killer);
        Component dramaticMessage = buildUnstableSmpDeathMessage(victim, killer);

        Bukkit.broadcast(dramaticMessage);

        for (Player online : Bukkit.getOnlinePlayers()) {
            online.playSound(online.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 1.0f);
            online.playSound(online.getLocation(), Sound.ENTITY_WITHER_SPAWN, 0.7f, 1.0f);
        }

        if (!plugin.getRankManager().isDeathbanExempt(victim)) {
            DeathbanRecord banRecord = plugin.getDeathbanManager().banPlayer(victim, causeLabel);
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (!victim.isOnline()) {
                    return;
                }
                if (victim.isDead()) {
                    victim.spigot().respawn();
                }
                victim.setGameMode(GameMode.SURVIVAL);
                victim.teleport(plugin.getSpawnManager().getSpawnLocation());
                victim.kick(plugin.getDeathbanManager().buildKickScreen(banRecord));
            });
        }
    }

    private Component buildUnstableSmpDeathMessage(Player victim, Player killer) {
        String vName = victim.getName();
        if (killer != null && !killer.equals(victim)) {
            return TextUtil.color(
                    TextUtil.SERVER_NAME + " &8» &4☠ &c&l" + vName +
                    " &7was &4eliminated &7by &c&l" + killer.getName() +
                    " &8[&4HARDCORE&8]"
            );
        }

        EntityDamageEvent lastDamage = victim.getLastDamageCause();
        EntityDamageEvent.DamageCause cause = lastDamage != null ? lastDamage.getCause() : EntityDamageEvent.DamageCause.CUSTOM;

        String detail = switch (cause) {
            case FALL -> "&7shattered from a fatal fall";
            case LAVA, FIRE, FIRE_TICK -> "&7was consumed by flames";
            case VOID -> "&7fell into the endless void";
            case DROWNING -> "&7drowned in the depths";
            case ENTITY_EXPLOSION, BLOCK_EXPLOSION -> "&7was obliterated in an explosion";
            case STARVATION -> "&7starved to death";
            case SUFFOCATION -> "&7suffocated inside solid blocks";
            default -> "&7met a tragic end";
        };

        return TextUtil.color(
                TextUtil.SERVER_NAME + " &8» &4☠ &c&l" + vName + " " + detail + " &8[&4HARDCORE&8]"
        );
    }

    private String resolveCauseLabel(Player victim, Player killer) {
        if (killer != null && !killer.equals(victim)) {
            return "Killed by " + killer.getName();
        }
        EntityDamageEvent lastDamage = victim.getLastDamageCause();
        if (lastDamage == null) {
            return "Hardcore Death";
        }
        return lastDamage.getCause().name().replace('_', ' ');
    }
}