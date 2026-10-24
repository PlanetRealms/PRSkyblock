package com.planetrealms.skyblock.planet.remote.event.player.invite;

import com.planetrealms.skyblock.planet.invite.PlanetInvite;
import com.planetrealms.skyblock.planet.remote.event.player.ForwardPlanetPlayerRPCEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.UUID;


/**
 * Event triggered when a player sends an invite to another player on a remote planet.
 * This event is used to notify the remote server that a player has sent an invite to another player.
 */
@Getter
public class ForwardPlanetPlayerInviteRemoveEvent extends ForwardPlanetPlayerRPCEvent<Boolean> {
    private final @NotNull PlanetInvite invite;

    public ForwardPlanetPlayerInviteRemoveEvent(@NotNull UUID planetId,
                                               @NotNull UUID playerId,
                                               @NotNull PlanetInvite invite) {
        super(planetId, playerId);
        this.invite = invite;
    }

    @Override
    public @NotNull Type getResponseType() {
        return Boolean.class;
    }
}
