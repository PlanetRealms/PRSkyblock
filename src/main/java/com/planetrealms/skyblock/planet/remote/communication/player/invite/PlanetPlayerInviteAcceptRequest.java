package com.planetrealms.skyblock.planet.remote.communication.player.invite;

import com.planetrealms.skyblock.planet.invite.PlanetInvite;
import com.planetrealms.skyblock.planet.remote.communication.player.PlanetPlayerRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.lang.reflect.Type;
import java.util.UUID;


/**
 * Event triggered when a player accepts an invitation to join a remote planet.
 * This event is used to notify the remote server that a player has accepted an invitation to a specific planet.
 */
@Getter
@NotNullByDefault
public class PlanetPlayerInviteAcceptRequest extends PlanetPlayerRequest<Boolean> {
    private final PlanetInvite invite;

    public PlanetPlayerInviteAcceptRequest(UUID planetId,
                                           UUID playerId,
                                           PlanetInvite invite) {
        super(planetId, playerId);
        this.invite = invite;
    }

    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
