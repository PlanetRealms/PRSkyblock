package gg.mylittleplanet.skyblock.planet.remote.planet.event.player;

import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.remote.planet.RemotePlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;


/**
 * Event triggered when a player sends an invite to another player on a remote planet.
 * This event is used to notify the remote server that a player has sent an invite to another player.
 */
@Getter
public class RemotePlanetPlayerInviteRemoveEvent extends RemotePlanetPlayerEvent {
    private final @NotNull PlanetInvite invite;
    private final @NotNull String remoteServer;

    public RemotePlanetPlayerInviteRemoveEvent(@NotNull RemotePlanetData planetData,
                                               @NotNull UUID playerId,
                                               @NotNull PlanetInvite invite,
                                               @NotNull String remoteServer) {
        super(planetData, playerId);
        this.invite = invite;
        this.remoteServer = remoteServer;
    }
}
