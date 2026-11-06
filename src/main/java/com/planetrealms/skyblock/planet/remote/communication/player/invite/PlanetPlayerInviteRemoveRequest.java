package com.planetrealms.skyblock.planet.remote.communication.player.invite;

import com.planetrealms.skyblock.planet.invite.PlanetInvite;
import com.planetrealms.skyblock.planet.remote.communication.player.PlanetPlayerRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.lang.reflect.Type;
import java.util.UUID;


/**
 * Event triggered when a player sends an invite to another player on a remote planet.
 * This event is used to notify the remote server that a player has sent an invite to another player.
 */
@Getter
@NotNullByDefault
public class PlanetPlayerInviteRemoveRequest extends PlanetPlayerRequest<Boolean> {
    private final PlanetInvite invite;

    public PlanetPlayerInviteRemoveRequest(UUID planetId,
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
