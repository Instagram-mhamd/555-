package com.kiro.hardcore.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.UUID;

public class KiroMenuHolder implements InventoryHolder {

    public enum MenuType {
        ADMIN_MAIN,
        RANK_PLAYERS,
        RANK_ASSIGN,
        WORLDS_CONTROL,
        SPAWN_CONTROL,
        DEATHBANS_LIST,
        INSPECTOR_PLAYERS,
        INSPECTOR_TARGET,
        TEAM_MAIN,
        TEAM_INVITE_PLAYERS,
        TEAM_INCOMING_INVITES
    }

    private final MenuType menuType;
    private final UUID targetUuid;
    private final int page;
    private Inventory inventory;

    public KiroMenuHolder(MenuType menuType) {
        this(menuType, null, 0);
    }

    public KiroMenuHolder(MenuType menuType, UUID targetUuid, int page) {
        this.menuType = menuType;
        this.targetUuid = targetUuid;
        this.page = page;
    }

    public MenuType getMenuType() {
        return menuType;
    }

    public UUID getTargetUuid() {
        return targetUuid;
    }

    public int getPage() {
        return page;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}