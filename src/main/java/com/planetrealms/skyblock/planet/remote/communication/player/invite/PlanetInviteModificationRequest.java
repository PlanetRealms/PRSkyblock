package com.planetrealms.skyblock.planet.remote.communication.player.invite;

import com.planetrealms.skyblock.planet.invite.PlanetInvite;
import com.planetrealms.skyblock.player.remote.communication.PlayerRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * Directed request to synchronize an invite cache on a specific backend.
 * Broadcasts are unnecessary because only backends hosting the involved players need it.
 */
@Getter
@NotNullByDefault
public final class PlanetInviteModificationRequest extends PlayerRequest<Boolean> {
    private final PlanetInvite invite;
    private final ModificationType modificationType;

    public PlanetInviteModificationRequest(
            UUID playerId,
            PlanetInvite invite,
            ModificationType modificationType
    ) {
        super(playerId);
        this.invite = invite;
        this.modificationType = modificationType;
    }

    @Override
    public Type getResponseType() {
        return Boolean.class;
    }

    public enum ModificationType {
        ADDITION,
        REMOVAL
    }
}
