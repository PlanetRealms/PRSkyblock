package gg.mylittleplanet.skyblock.planet.remote.planet.event.player;

import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.remote.planet.RemotePlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;


/**
 * Event triggered when a player accepts an invitation to join a remote planet.
 * This event is used to notify the remote server that a player has accepted an invitation to a specific planet.
 */
@Getter
public class RemotePlanetPlayerInviteAcceptEvent extends RemotePlanetPlayerEvent {
    private final @NotNull String remoteServer;
    private final @NotNull PlanetInvite invite;

    public RemotePlanetPlayerInviteAcceptEvent(@NotNull RemotePlanetData planetData,
                                               @NotNull UUID playerId,
                                               @NotNull String remoteServer,
                                               @NotNull PlanetInvite invite) {
        super(planetData, playerId);
        this.remoteServer = remoteServer;
        this.invite = invite;
    }
}
