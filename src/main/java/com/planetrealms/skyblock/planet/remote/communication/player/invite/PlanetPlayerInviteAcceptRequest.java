package com.planetrealms.skyblock.planet.remote.communication.player.invite;

import com.planetrealms.skyblock.planet.invite.PlanetInvite;
import com.planetrealms.skyblock.planet.remote.communication.player.PlanetPlayerRPCRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.UUID;


/**
 * Event triggered when a player accepts an invitation to join a remote planet.
 * This event is used to notify the remote server that a player has accepted an invitation to a specific planet.
 */
@Getter
public class PlanetPlayerInviteAcceptRequest extends PlanetPlayerRPCRequest<Boolean> {
    private final @NotNull PlanetInvite invite;

    public PlanetPlayerInviteAcceptRequest(@NotNull UUID planetId,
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
