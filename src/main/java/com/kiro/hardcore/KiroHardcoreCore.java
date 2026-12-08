package com.kiro.hardcore;

import com.kiro.hardcore.command.MenuCommands;
import com.kiro.hardcore.gui.AdminGui;
import com.kiro.hardcore.gui.GuiListener;
import com.kiro.hardcore.gui.RankGui;
import com.kiro.hardcore.gui.TeamGui;
import com.kiro.hardcore.listener.CommandRestrictionListener;
import com.kiro.hardcore.listener.DeathListener;
import com.kiro.hardcore.listener.OptimizationListener;
import com.kiro.hardcore.listener.PlayerLifecycleListener;
import com.kiro.hardcore.listener.WorldProtectionListener;
import com.kiro.hardcore.manager.DeathbanManager;
import com.kiro.hardcore.manager.RankManager;
import com.kiro.hardcore.manager.ScoreboardTabManager;
import com.kiro.hardcore.manager.SpawnManager;
import com.kiro.hardcore.manager.TeamManager;
import com.kiro.hardcore.manager.WorldManager;
import com.kiro.hardcore.util.AnvilInputManager;
import com.kiro.hardcore.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public final class KiroHardcoreCore extends JavaPlugin {

    private RankManager rankManager;
    private SpawnManager spawnManager;
    private WorldManager worldManager;
    private DeathbanManager deathbanManager;
    private TeamManager teamManager;
    private ScoreboardTabManager scoreboardTabManager;
    private AnvilInputManager anvilInputManager;

    private RankGui rankGui;
    private TeamGui teamGui;
    private AdminGui adminGui;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        TextUtil.init(this);

        this.rankManager = new RankManager(this);
        this.spawnManager = new SpawnManager(this);
        this.worldManager = new WorldManager(this);
        this.deathbanManager = new DeathbanManager(this);
        this.teamManager = new TeamManager(this);
        this.anvilInputManager = new AnvilInputManager(this);

        this.rankGui = new RankGui(this);
        this.teamGui = new TeamGui(this);
        this.adminGui = new AdminGui(this);
        this.scoreboardTabManager = new ScoreboardTabManager(this);

        registerCommands();
        registerListeners();

        this.scoreboardTabManager.start();
        OptimizationListener.startSilentClearLagTask(this);

        for (Player online : Bukkit.getOnlinePlayers()) {
            rankManager.enforceCreativeRestriction(online);
            rankManager.applyTabName(online);
            scoreboardTabManager.setupPlayer(online);
        }
    }

    @Override
    public void onDisable() {
        if (scoreboardTabManager != null) {
            scoreboardTabManager.stop();
        }
        if (rankManager != null) {
            rankManager.save();
        }
        if (deathbanManager != null) {
            deathbanManager.save();
        }
        if (teamManager != null) {
            teamManager.save();
        }
        saveConfig();
    }

    private void registerCommands() {
        MenuCommands menuCommands = new MenuCommands(this);
        for (String name : List.of("admin", "ranks", "worlds", "spawn", "deathbans", "team")) {
            PluginCommand cmd = getCommand(name);
            if (cmd != null) {
                cmd.setExecutor(menuCommands);
                cmd.setTabCompleter(menuCommands);
            }
        }
    }

    private void registerListeners() {
        PluginManager pm = getServer().getPluginManager();
        pm.registerEvents(anvilInputManager, this);
        pm.registerEvents(new GuiListener(this), this);
        pm.registerEvents(new PlayerLifecycleListener(this), this);
        pm.registerEvents(new CommandRestrictionListener(this), this);
        pm.registerEvents(new WorldProtectionListener(this), this);
        pm.registerEvents(new DeathListener(this), this);
        pm.registerEvents(new OptimizationListener(this), this);
    }

    public RankManager getRankManager() {
        return rankManager;
    }

    public SpawnManager getSpawnManager() {
        return spawnManager;
    }

    public WorldManager getWorldManager() {
        return worldManager;
    }

    public DeathbanManager getDeathbanManager() {
        return deathbanManager;
    }

    public TeamManager getTeamManager() {
        return teamManager;
    }

    public ScoreboardTabManager getScoreboardTabManager() {
        return scoreboardTabManager;
    }

    public AnvilInputManager getAnvilInputManager() {
        return anvilInputManager;
    }

    public RankGui getRankGui() {
        return rankGui;
    }

    public TeamGui getTeamGui() {
        return teamGui;
    }

    public AdminGui getAdminGui() {
        return adminGui;
    }
}