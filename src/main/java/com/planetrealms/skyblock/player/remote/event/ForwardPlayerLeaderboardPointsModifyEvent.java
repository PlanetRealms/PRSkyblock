package com.planetrealms.skyblock.player.remote.event;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * Represents an event that is triggered when leaderboard points are updated on a remote server.
 */
@Getter
public class ForwardPlayerLeaderboardPointsModifyEvent extends ForwardPlayerRPCEvent<Boolean> {
    private final @NotNull String leaderboardName;
    private final double previousValue;
    private final double newValue;

    public ForwardPlayerLeaderboardPointsModifyEvent(@NotNull UUID playerId,
                                                    @NotNull String leaderboardName,
                                                    double previousValue,
                                                    double newValue) {
        super(playerId);
        this.leaderboardName = leaderboardName;
        this.previousValue = previousValue;
        this.newValue = newValue;
    }

    @Override
    public @NotNull Type getResponseType() {
        return Boolean.class;
    }
}
