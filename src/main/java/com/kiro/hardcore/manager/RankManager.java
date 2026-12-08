package com.kiro.hardcore.manager;

import com.kiro.hardcore.KiroHardcoreCore;
import com.kiro.hardcore.model.Rank;
import com.kiro.hardcore.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class RankManager {

    private final KiroHardcoreCore plugin;
    private final File file;
    private FileConfiguration config;
    private final Map<UUID, Rank> ranks = new ConcurrentHashMap<>();

    public RankManager(KiroHardcoreCore plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "ranks.yml");
        load();
    }

    public void load() {
        if (!file.exists()) {
            plugin.saveResource("ranks.yml", false);
        }
        this.config = YamlConfiguration.loadConfiguration(file);
        this.ranks.clear();

        ConfigurationSection section = config.getConfigurationSection("players");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                try {
                    UUID uuid = UUID.fromString(key);
                    Rank rank = Rank.fromString(section.getString(key));
                    ranks.put(uuid, rank);
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
    }

    public void save() {
        config.set("players", null);
        for (Map.Entry<UUID, Rank> entry : ranks.entrySet()) {
            config.set("players." + entry.getKey().toString(), entry.getValue().name());
        }
        try {
            config.save(file);
        } catch (IOException ex) {
            plugin.getLogger().severe("Failed to save ranks.yml: " + ex.getMessage());
        }
    }

    public Rank getRank(UUID uuid) {
        return ranks.getOrDefault(uuid, Rank.MEMBER);
    }

    public Rank getRank(Player player) {
        if (player.isOp() && getRank(player.getUniqueId()) == Rank.MEMBER) {
            return Rank.OWNER;
        }
        return getRank(player.getUniqueId());
    }

    public void setRank(UUID uuid, Rank rank) {
        if (rank == Rank.MEMBER) {
            ranks.remove(uuid);
        } else {
            ranks.put(uuid, rank);
        }
        save();

        Player online = Bukkit.getPlayer(uuid);
        if (online != null && online.isOnline()) {
            enforceCreativeRestriction(online);
            applyTabName(online);
            plugin.getScoreboardTabManager().updatePlayer(online);
        }
    }

    public boolean canUseCreative(Player player) {
        if (player.isOp()) {
            return true;
        }
        return getRank(player.getUniqueId()) == Rank.OWNER;
    }

    public boolean isStaff(Player player) {
        if (player.isOp()) {
            return true;
        }
        return getRank(player.getUniqueId()).isStaff();
    }

    public boolean canViewRam(Player player) {
        return isStaff(player);
    }

    public boolean isDeathbanExempt(Player player) {
        if (player.isOp()) {
            return true;
        }
        return getRank(player.getUniqueId()) == Rank.OWNER;
    }

    public void enforceCreativeRestriction(Player player) {
        if (player.getGameMode() == GameMode.CREATIVE && !canUseCreative(player)) {
            player.setGameMode(GameMode.SURVIVAL);
            player.sendMessage(TextUtil.prefixed("&cوضع الإبداع (Creative) حصري لرتبة OWNER أو الـ OP فقط!"));
        }
    }

    public void applyTabName(Player player) {
        Rank rank = getRank(player);
        String teamTag = "";
        var team = plugin.getTeamManager().getTeamByPlayer(player.getUniqueId());
        if (team != null) {
            teamTag = " &8[&e" + team.getName() + "&8]";
        }
        player.playerListName(TextUtil.color(rank.getTabPrefix() + player.getName() + teamTag));
    }
}