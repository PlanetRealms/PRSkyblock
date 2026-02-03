package gg.mylittleplanet.skyblock.player.exception;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class PlayerLockedException extends Exception {

    public PlayerLockedException(@NotNull UUID planetId) {
        super("Player " + planetId + " is locked by another server already");
    }
}