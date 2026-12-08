package com.kiro.hardcore.manager;

import com.kiro.hardcore.KiroHardcoreCore;
import com.kiro.hardcore.model.Team;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class TeamManager {

    private final KiroHardcoreCore plugin;
    private final File file;
    private FileConfiguration config;

    private final Map<String, Team> teamsByKey = new HashMap<>();
    private final Map<UUID, Team> teamsByPlayer = new HashMap<>();
    private final Map<UUID, Set<String>> pendingInvites = new HashMap<>();

    public TeamManager(KiroHardcoreCore plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "teams.yml");
        load();
    }

    public void load() {
        if (!file.exists()) {
            try {
                file.getParentFile().mkdirs();
                file.createNewFile();
            } catch (IOException ex) {
                plugin.getLogger().severe("Failed to create teams.yml: " + ex.getMessage());
            }
        }
        this.config = YamlConfiguration.loadConfiguration(file);
        this.teamsByKey.clear();
        this.teamsByPlayer.clear();

        ConfigurationSection section = config.getConfigurationSection("teams");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                String name = section.getString(key + ".name", key);
                String leaderRaw = section.getString(key + ".leader");
                if (leaderRaw == null) {
                    continue;
                }
                try {
                    UUID leader = UUID.fromString(leaderRaw);
                    Set<UUID> members = new HashSet<>();
                    for (String m : section.getStringList(key + ".members")) {
                        try {
                            members.add(UUID.fromString(m));
                        } catch (IllegalArgumentException ignored) {
                        }
                    }
                    Team team = new Team(name, leader, members);
                    teamsByKey.put(name.toLowerCase(), team);
                    for (UUID member : team.getMembers()) {
                        teamsByPlayer.put(member, team);
                    }
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
    }

    public void save() {
        config.set("teams", null);
        for (Team team : teamsByKey.values()) {
            String key = team.getName().toLowerCase();
            config.set("teams." + key + ".name", team.getName());
            config.set("teams." + key + ".leader", team.getLeader().toString());
            List<String> memberIds = new ArrayList<>();
            for (UUID member : team.getMembers()) {
                memberIds.add(member.toString());
            }
            config.set("teams." + key + ".members", memberIds);
        }
        try {
            config.save(file);
        } catch (IOException ex) {
            plugin.getLogger().severe("Failed to save teams.yml: " + ex.getMessage());
        }
    }

    public Team getTeamByPlayer(UUID uuid) {
        return teamsByPlayer.get(uuid);
    }

    public Team getTeamByName(String name) {
        if (name == null) {
            return null;
        }
        return teamsByKey.get(name.toLowerCase());
    }

    public boolean createTeam(Player leader, String rawName) {
        String cleanName = rawName.trim().replaceAll("[^a-zA-Z0-9_\\-]", "");
        if (cleanName.isEmpty() || cleanName.length() > 16) {
            return false;
        }
        if (teamsByPlayer.containsKey(leader.getUniqueId())) {
            return false;
        }
        if (teamsByKey.containsKey(cleanName.toLowerCase())) {
            return false;
        }

        Team team = new Team(cleanName, leader.getUniqueId());
        teamsByKey.put(cleanName.toLowerCase(), team);
        teamsByPlayer.put(leader.getUniqueId(), team);
        pendingInvites.remove(leader.getUniqueId());
        save();
        plugin.getRankManager().applyTabName(leader);
        return true;
    }

    public void leaveOrDisband(Player player) {
        Team team = teamsByPlayer.get(player.getUniqueId());
        if (team == null) {
            return;
        }
        if (team.isLeader(player.getUniqueId())) {
            for (UUID memberUuid : new HashSet<>(team.getMembers())) {
                teamsByPlayer.remove(memberUuid);
                Player online = Bukkit.getPlayer(memberUuid);
                if (online != null && online.isOnline()) {
                    plugin.getRankManager().applyTabName(online);
                }
            }
            teamsByKey.remove(team.getName().toLowerCase());
        } else {
            team.removeMember(player.getUniqueId());
            teamsByPlayer.remove(player.getUniqueId());
            plugin.getRankManager().applyTabName(player);
        }
        save();
    }

    public void sendInvite(UUID targetUuid, Team team) {
        pendingInvites.computeIfAbsent(targetUuid, k -> new HashSet<>()).add(team.getName().toLowerCase());
    }

    public List<Team> getPendingInvites(UUID playerUuid) {
        Set<String> keys = pendingInvites.getOrDefault(playerUuid, Set.of());
        List<Team> result = new ArrayList<>();
        for (String key : keys) {
            Team team = teamsByKey.get(key);
            if (team != null) {
                result.add(team);
            }
        }
        return result;
    }

    public boolean acceptInvite(Player player, String teamName) {
        Set<String> keys = pendingInvites.get(player.getUniqueId());
        if (keys == null || !keys.contains(teamName.toLowerCase())) {
            return false;
        }
        Team team = teamsByKey.get(teamName.toLowerCase());
        if (team == null) {
            keys.remove(teamName.toLowerCase());
            return false;
        }
        if (teamsByPlayer.containsKey(player.getUniqueId())) {
            return false;
        }

        team.addMember(player.getUniqueId());
        teamsByPlayer.put(player.getUniqueId(), team);
        pendingInvites.remove(player.getUniqueId());
        save();
        plugin.getRankManager().applyTabName(player);
        return true;
    }

    public void declineInvite(UUID playerUuid, String teamName) {
        Set<String> keys = pendingInvites.get(playerUuid);
        if (keys != null) {
            keys.remove(teamName.toLowerCase());
        }
    }
}