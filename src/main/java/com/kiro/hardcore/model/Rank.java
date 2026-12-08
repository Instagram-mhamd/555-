package com.kiro.hardcore.model;

import org.bukkit.Material;

public enum Rank {
    OWNER("&6&lOWNER", "&6", 4, Material.NETHER_STAR),
    ADMIN("&c&lADMIN", "&c", 3, Material.REDSTONE_BLOCK),
    VIP("&9&lVIP", "&9", 2, Material.LAPIS_BLOCK),
    MEMBER("&fMEMBER", "&f", 1, Material.IRON_INGOT);

    private final String display;
    private final String nameColor;
    private final int weight;
    private final Material icon;

    Rank(String display, String nameColor, int weight, Material icon) {
        this.display = display;
        this.nameColor = nameColor;
        this.weight = weight;
        this.icon = icon;
    }

    public String getDisplay() {
        return display;
    }

    public String getNameColor() {
        return nameColor;
    }

    public int getWeight() {
        return weight;
    }

    public Material getIcon() {
        return icon;
    }

    public String getTabPrefix() {
        return display + " &8| " + nameColor;
    }

    public boolean isStaff() {
        return this == OWNER || this == ADMIN;
    }

    public static Rank fromString(String raw) {
        if (raw == null || raw.isBlank()) {
            return MEMBER;
        }
        try {
            return Rank.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return MEMBER;
        }
    }
}