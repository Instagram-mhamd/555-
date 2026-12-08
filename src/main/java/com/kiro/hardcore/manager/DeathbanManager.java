package com.kiro.hardcore.manager;

import com.kiro.hardcore.KiroHardcoreCore;
import com.kiro.hardcore.model.DeathbanRecord;
import com.kiro.hardcore.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class DeathbanManager {

    private final KiroHardcoreCore plugin;
    private final File file;
    private FileConfiguration config;
    private final Map<UUID, DeathbanRecord> bans = new ConcurrentHashMap<>();

    public DeathbanManager(KiroHardcoreCore plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "deathbans.yml");
        load();
    }

    public void load() {
        if (!file.exists()) {
            try {
                file.getParentFile().mkdirs();
                file.createNewFile();
            } catch (IOException ex) {
                plugin.getLogger().severe("Failed to create deathbans.yml: " + ex.getMessage());
            }
        }
        this.config = YamlConfiguration.loadConfiguration(file);
        this.bans.clear();

        ConfigurationSection section = config.getConfigurationSection("bans");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                try {
                    UUID uuid = UUID.fromString(key);
                    String name = section.getString(key + ".name", "Unknown");
                    long expiresAt = section.getLong(key + ".expires-at", 0L);
                    String cause = section.getString(key + ".cause", "Hardcore Death");
                    DeathbanRecord record = new DeathbanRecord(uuid, name, expiresAt, cause);
                    if (!record.isExpired()) {
                        bans.put(uuid, record);
                    }
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
    }

    public synchronized void save() {
        config.set("bans", null);
        for (DeathbanRecord record : bans.values()) {
            if (!record.isExpired()) {
                String path = "bans." + record.uuid().toString();
                config.set(path + ".name", record.playerName());
                config.set(path + ".expires-at", record.expiresAtMillis());
                config.set(path + ".cause", record.deathCause());
            }
        }
        try {
            config.save(file);
        } catch (IOException ex) {
            plugin.getLogger().severe("Failed to save deathbans.yml: " + ex.getMessage());
        }
    }

    public long getBanDurationMillis() {
        long seconds = Math.max(1L, plugin.getConfig().getLong("deathban.duration-seconds", 3600L));
        return seconds * 1000L;
    }

    public DeathbanRecord banPlayer(Player player, String deathCause) {
        long expiresAt = System.currentTimeMillis() + getBanDurationMillis();
        DeathbanRecord record = new DeathbanRecord(player.getUniqueId(), player.getName(), expiresAt, deathCause);
        bans.put(player.getUniqueId(), record);
        save();
        return record;
    }

    public DeathbanRecord getActiveBan(UUID uuid) {
        DeathbanRecord record = bans.get(uuid);
        if (record == null) {
            return null;
        }
        if (record.isExpired()) {
            bans.remove(uuid);
            Bukkit.getScheduler().runTask(plugin, this::save);
            return null;
        }
        return record;
    }

    public boolean unban(UUID uuid) {
        DeathbanRecord removed = bans.remove(uuid);
        if (removed != null) {
            save();
            return true;
        }
        return false;
    }

    public boolean unbanByName(String playerName) {
        if (playerName == null || playerName.isBlank()) {
            return false;
        }
        for (DeathbanRecord record : new ArrayList<>(bans.values())) {
            if (record.playerName().equalsIgnoreCase(playerName.trim())) {
                bans.remove(record.uuid());
                save();
                return true;
            }
        }
        OfflinePlayer offline = Bukkit.getOfflinePlayerIfCached(playerName.trim());
        if (offline != null) {
            return unban(offline.getUniqueId());
        }
        return false;
    }

    public List<DeathbanRecord> getAllActiveBans() {
        List<DeathbanRecord> list = new ArrayList<>();
        boolean dirty = false;
        for (DeathbanRecord record : new ArrayList<>(bans.values())) {
            if (record.isExpired()) {
                bans.remove(record.uuid());
                dirty = true;
            } else {
                list.add(record);
            }
        }
        if (dirty) {
            save();
        }
        list.sort(Comparator.comparingLong(DeathbanRecord::expiresAtMillis));
        return list;
    }

    public Component buildKickScreen(DeathbanRecord record) {
        String remaining = TextUtil.formatDuration(record.getRemainingMillis());
        return TextUtil.color(
                TextUtil.SERVER_NAME + "\n\n" +
                "&4☠ &cلقد تم إقصاؤك مؤقتاً بسبب الموت في الهاردكور!\n" +
                "&7سبب الموت: &f" + record.deathCause() + "\n\n" +
                "&eالوقت المتبقي لفك الحظر: &c&l" + remaining + "\n" +
                "&8يمكنك العودة للعب بعد انتهاء المدة."
        );
    }
}