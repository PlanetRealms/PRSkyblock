package gg.mylittleplanet.skyblock.planet.remote.event.player.invite;

import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerRPCEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.UUID;


/**
 * Event triggered when a player accepts an invitation to join a remote planet.
 * This event is used to notify the remote server that a player has accepted an invitation to a specific planet.
 */
@Getter
public class RemotePlanetPlayerInviteAcceptEvent extends RemotePlanetPlayerRPCEvent<Boolean> {
    private final @NotNull PlanetInvite invite;

    public RemotePlanetPlayerInviteAcceptEvent(@NotNull UUID planetId,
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
