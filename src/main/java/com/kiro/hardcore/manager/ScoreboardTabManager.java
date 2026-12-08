package com.kiro.hardcore.manager;

import com.kiro.hardcore.KiroHardcoreCore;
import com.kiro.hardcore.model.Rank;
import com.kiro.hardcore.util.TextUtil;
import io.papermc.paper.scoreboard.numbers.NumberFormat;
import org.bukkit.Bukkit;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ScoreboardTabManager {

    private static final String OBJECTIVE_NAME = "kiro_sidebar";
    private static final String[] ENTRIES = {
            "§0", "§1", "§2", "§3", "§4", "§5", "§6", "§7", "§8"
    };

    private final KiroHardcoreCore plugin;
    private final Map<UUID, Scoreboard> playerBoards = new ConcurrentHashMap<>();
    private BukkitTask task;

    public ScoreboardTabManager(KiroHardcoreCore plugin) {
        this.plugin = plugin;
    }

    public void start() {
        stop();
        this.task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                updatePlayer(player);
            }
        }, 20L, 20L);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        playerBoards.clear();
    }

    public void setupPlayer(Player player) {
        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
        Objective objective = board.registerNewObjective(
                OBJECTIVE_NAME,
                Criteria.DUMMY,
                TextUtil.color(TextUtil.SERVER_NAME)
        );
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);
        objective.numberFormat(NumberFormat.blank());

        for (int i = 0; i < ENTRIES.length; i++) {
            String entry = ENTRIES[i];
            Team team = board.registerNewTeam("line_" + i);
            team.addEntry(entry);
            objective.getScore(entry).setScore(ENTRIES.length - i);
        }

        playerBoards.put(player.getUniqueId(), board);
        player.setScoreboard(board);
        updatePlayer(player);
    }

    public void removePlayer(Player player) {
        playerBoards.remove(player.getUniqueId());
    }

    public void updatePlayer(Player player) {
        if (!player.isOnline()) {
            return;
        }
        Scoreboard board = playerBoards.get(player.getUniqueId());
        if (board == null) {
            setupPlayer(player);
            return;
        }

        Rank rank = plugin.getRankManager().getRank(player);
        int kills = player.getStatistic(Statistic.PLAYER_KILLS);
        int deaths = player.getStatistic(Statistic.DEATHS);
        int ping = player.getPing();
        int online = Bukkit.getOnlinePlayers().size();
        int max = Bukkit.getMaxPlayers();

        var teamObj = plugin.getTeamManager().getTeamByPlayer(player.getUniqueId());
        String teamLine = (teamObj == null) ? "&7Team: &8None" : "&7Team: &e" + teamObj.getName();

        String[] lines = new String[]{
                "&8&m------------------",
                "&7Rank: " + rank.getDisplay(),
                teamLine,
                " ",
                "&cKills: &c" + kills,
                "&cDeaths: &c" + deaths,
                "&fPing: &f" + ping + "ms",
                "&aOnline: &a" + online + "&7/&a" + max,
                "&8&m------------------ "
        };

        for (int i = 0; i < ENTRIES.length; i++) {
            Team lineTeam = board.getTeam("line_" + i);
            if (lineTeam != null) {
                lineTeam.prefix(TextUtil.color(lines[i]));
            }
        }

        updateTablist(player, kills, deaths, ping, online, max);
    }

    private void updateTablist(Player player, int kills, int deaths, int ping, int online, int max) {
        String headerStr = "\n" + TextUtil.SERVER_NAME + "\n&7Hardcore Survival SMP\n";

        StringBuilder footer = new StringBuilder();
        footer.append("\n&aOnline: &a").append(online).append("&7/&a").append(max)
              .append(" &8| &fPing: &f").append(ping).append("ms\n")
              .append("&cKills: &c").append(kills)
              .append(" &8| &cDeaths: &c").append(deaths).append("\n");

        if (plugin.getRankManager().canViewRam(player)) {
            Runtime runtime = Runtime.getRuntime();
            long maxMb = runtime.maxMemory() / (1024L * 1024L);
            long usedMb = (runtime.totalMemory() - runtime.freeMemory()) / (1024L * 1024L);
            footer.append("&7RAM: &e").append(usedMb).append("MB &7/ &e").append(maxMb).append("MB\n");
        }

        player.sendPlayerListHeaderAndFooter(
                TextUtil.color(headerStr),
                TextUtil.color(footer.toString())
        );
    }
}