package com.planetrealms.skyblock.planet.remote.communication.player.member;

import com.planetrealms.skyblock.planet.remote.communication.PlanetRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * Event triggered when a player is kicked from a remote planet.
 * This event is used to notify the system that a player has been removed from a specific remote planet.
 */
@Getter
@NotNullByDefault
public class PlanetMemberKickRequest extends PlanetRequest<Boolean> {
    private final @Nullable UUID playerId;
    private final UUID kickedPlayerId;
    private final HandlingType handlingType;

    public PlanetMemberKickRequest(UUID planetId,
                                   @Nullable UUID playerId,
                                   UUID kickedPlayerId,
                                   HandlingType handlingType) {
        super(planetId);
        this.playerId = playerId;
        this.kickedPlayerId = kickedPlayerId;
        this.handlingType = handlingType;
    }

    @Override
    public Type getResponseType() {
        return Boolean.class;
    }

    public enum HandlingType {
        PLAYER,
        PLANET
    }
}
