package com.kiro.hardcore.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public final class TextUtil {

    public static final String SERVER_NAME = "&c&lKIRO HARDCORE";
    public static final String PREFIX = "&c&lKIRO HARDCORE &8» &r";

    private static final LegacyComponentSerializer AMPERSAND = LegacyComponentSerializer.legacyAmpersand();

    public static NamespacedKey KEY_ACTION;
    public static NamespacedKey KEY_TARGET;
    public static NamespacedKey KEY_VALUE;
    public static NamespacedKey KEY_PAGE;

    private TextUtil() {
    }

    public static void init(Plugin plugin) {
        KEY_ACTION = new NamespacedKey(plugin, "kiro_action");
        KEY_TARGET = new NamespacedKey(plugin, "kiro_target");
        KEY_VALUE = new NamespacedKey(plugin, "kiro_value");
        KEY_PAGE = new NamespacedKey(plugin, "kiro_page");
    }

    public static Component color(String input) {
        if (input == null || input.isEmpty()) {
            return Component.empty();
        }
        return AMPERSAND.deserialize(input).decoration(TextDecoration.ITALIC, false);
    }

    public static Component prefixed(String message) {
        return color(PREFIX + message);
    }

    public static List<Component> colorList(List<String> lines) {
        List<Component> result = new ArrayList<>(lines.size());
        for (String line : lines) {
            result.add(color(line));
        }
        return result;
    }

    public static ItemStack createItem(Material material, String name, String... loreLines) {
        return createItem(material, name, Arrays.asList(loreLines));
    }

    public static ItemStack createItem(Material material, String name, List<String> loreLines) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(color(name));
            if (loreLines != null && !loreLines.isEmpty()) {
                meta.lore(colorList(loreLines));
            }
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ADDITIONAL_TOOLTIP);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack createHead(UUID playerUuid, String name, List<String> loreLines) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        if (meta != null) {
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(playerUuid);
            meta.setOwningPlayer(offlinePlayer);
            meta.displayName(color(name));
            if (loreLines != null && !loreLines.isEmpty()) {
                meta.lore(colorList(loreLines));
            }
            head.setItemMeta(meta);
        }
        return head;
    }

    public static ItemStack withAction(ItemStack item, String action) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(KEY_ACTION, PersistentDataType.STRING, action);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack withActionAndTarget(ItemStack item, String action, String target) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(KEY_ACTION, PersistentDataType.STRING, action);
            pdc.set(KEY_TARGET, PersistentDataType.STRING, target);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack withActionValue(ItemStack item, String action, String value) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(KEY_ACTION, PersistentDataType.STRING, action);
            pdc.set(KEY_VALUE, PersistentDataType.STRING, value);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack withActionTargetAndValue(ItemStack item, String action, String target, String value) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(KEY_ACTION, PersistentDataType.STRING, action);
            pdc.set(KEY_TARGET, PersistentDataType.STRING, target);
            pdc.set(KEY_VALUE, PersistentDataType.STRING, value);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack withActionAndPage(ItemStack item, String action, int page) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(KEY_ACTION, PersistentDataType.STRING, action);
            pdc.set(KEY_PAGE, PersistentDataType.INTEGER, page);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static String getStringTag(ItemStack item, NamespacedKey key) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }
        return item.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.STRING);
    }

    public static Integer getIntTag(ItemStack item, NamespacedKey key) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }
        return item.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.INTEGER);
    }

    public static ItemStack fillerPane() {
        return createItem(Material.BLACK_STAINED_GLASS_PANE, " ");
    }

    public static String formatDuration(long millis) {
        if (millis <= 0L) {
            return "0s";
        }
        long totalSeconds = millis / 1000L;
        long days = totalSeconds / 86400L;
        long hours = (totalSeconds % 86400L) / 3600L;
        long minutes = (totalSeconds % 3600L) / 60L;
        long seconds = totalSeconds % 60L;

        StringBuilder sb = new StringBuilder();
        if (days > 0) sb.append(days).append("d ");
        if (hours > 0) sb.append(hours).append("h ");
        if (minutes > 0) sb.append(minutes).append("m ");
        sb.append(seconds).append("s");
        return sb.toString().trim();
    }
}