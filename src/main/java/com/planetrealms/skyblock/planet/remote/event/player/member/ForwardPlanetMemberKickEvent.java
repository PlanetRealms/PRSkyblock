package com.planetrealms.skyblock.planet.remote.event.player.member;

import com.planetrealms.skyblock.planet.remote.event.ForwardPlanetEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * Event triggered when a player is kicked from a remote planet.
 * This event is used to notify the system that a player has been removed from a specific remote planet.
 */
@Getter
public class ForwardPlanetMemberKickEvent extends ForwardPlanetEvent<Boolean> {
    private final @Nullable UUID playerId;
    private final @NotNull UUID kickedPlayerId;
    private final @NotNull HandlingType handlingType;

    public ForwardPlanetMemberKickEvent(@NotNull UUID planetId,
                                       @Nullable UUID playerId,
                                       @NotNull UUID kickedPlayerId,
                                       @NotNull HandlingType handlingType) {
        super(planetId);
        this.playerId = playerId;
        this.kickedPlayerId = kickedPlayerId;
        this.handlingType = handlingType;
    }

    @Override
    public @NotNull Type getResponseType() {
        return Boolean.class;
    }

    public enum HandlingType {
        PLAYER,
        PLANET
    }
}
