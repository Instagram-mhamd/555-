package com.kiro.hardcore.listener;

import com.kiro.hardcore.KiroHardcoreCore;
import com.kiro.hardcore.util.TextUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import java.util.Set;

public class CommandRestrictionListener implements Listener {

    private static final Set<String> BLOCKED_TELEPORT_COMMANDS = Set.of(
            "tp", "teleport", "tpa", "tpahere", "tpaccept", "tpyes", "tpadeny", "tpdeny",
            "tpo", "tpohere", "home", "homes", "sethome", "delhome",
            "warp", "warps", "setwarp", "delwarp", "rtp", "wild"
    );

    private final KiroHardcoreCore plugin;

    public CommandRestrictionListener(KiroHardcoreCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCommandPreprocess(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        String rawMessage = event.getMessage().trim();
        if (!rawMessage.startsWith("/")) {
            return;
        }

        String withoutSlash = rawMessage.substring(1).trim();
        if (withoutSlash.isEmpty()) {
            return;
        }

        String[] parts = withoutSlash.split("\\s+");
        String baseCmd = parts[0].toLowerCase();
        int colonIdx = baseCmd.indexOf(':');
        if (colonIdx != -1) {
            baseCmd = baseCmd.substring(colonIdx + 1);
        }

        if (!plugin.getRankManager().canUseCreative(player)) {
            if (baseCmd.equals("gmc")) {
                event.setCancelled(true);
                player.sendMessage(TextUtil.prefixed("&cوضع الإبداع (Creative) محصور لرتبة OWNER أو الـ OP فقط!"));
                return;
            }
            if ((baseCmd.equals("gamemode") || baseCmd.equals("gm")) && parts.length >= 2) {
                String modeArg = parts[1].toLowerCase();
                if (modeArg.equals("creative") || modeArg.equals("c") || modeArg.equals("1")) {
                    event.setCancelled(true);
                    player.sendMessage(TextUtil.prefixed("&cوضع الإبداع (Creative) محصور لرتبة OWNER أو الـ OP فقط!"));
                    return;
                }
            }
        }

        if (!plugin.getRankManager().isStaff(player) && BLOCKED_TELEPORT_COMMANDS.contains(baseCmd)) {
            event.setCancelled(true);
            player.sendMessage(TextUtil.prefixed("&cأوامر الانتقال (/tp, /tpa, /home, /warp, /rtp) معطلة في هذا السيرفر!"));
        }
    }
}