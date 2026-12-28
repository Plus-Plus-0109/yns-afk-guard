package com.yanostar.ynsafkguard.config;

/**
 * Per-feature activation policy.
 *
 * <p>OFF disables the check, SINGLEPLAYER only runs in a real singleplayer
 * world (where the game can actually be paused), ALWAYS runs everywhere and
 * disconnects instead of pausing on multiplayer servers.</p>
 */
public enum ActivationMode {
    OFF("off"),
    SINGLEPLAYER("singleplayer"),
    ALWAYS("always");

    private final String id;

    ActivationMode(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public boolean isEnabled() {
        return this != OFF;
    }
}
