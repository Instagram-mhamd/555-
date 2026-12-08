package com.kiro.hardcore.command;

import com.kiro.hardcore.KiroHardcoreCore;
import com.kiro.hardcore.util.TextUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public class MenuCommands implements CommandExecutor, TabCompleter {

    private final KiroHardcoreCore plugin;

    public MenuCommands(KiroHardcoreCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(TextUtil.prefixed("&cهذا الأمر متاح داخل اللعبة فقط."));
            return true;
        }

        String cmd = command.getName().toLowerCase();
        if (cmd.equals("team")) {
            plugin.getTeamGui().openTeamMain(player);
            return true;
        }

        if (!plugin.getRankManager().isStaff(player)) {
            player.sendMessage(TextUtil.prefixed("&cهذا الأمر مخصص للإدارة فقط!"));
            return true;
        }

        switch (cmd) {
            case "admin" -> plugin.getAdminGui().openMainMenu(player);
            case "ranks" -> plugin.getRankGui().openPlayersList(player, 0);
            case "worlds" -> plugin.getAdminGui().openWorldsControl(player);
            case "spawn" -> plugin.getAdminGui().openSpawnControl(player);
            case "deathbans" -> plugin.getAdminGui().openDeathbansList(player, 0);
            default -> {
            }
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        return Collections.emptyList();
    }
}