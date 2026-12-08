package com.kiro.hardcore.model;

import java.util.UUID;

public record DeathbanRecord(UUID uuid, String playerName, long expiresAtMillis, String deathCause) {

    public boolean isExpired() {
        return System.currentTimeMillis() >= expiresAtMillis;
    }

    public long getRemainingMillis() {
        return Math.max(0L, expiresAtMillis - System.currentTimeMillis());
    }
}