package gg.mylittleplanet.skyblock.planet.remote.event.player.invite;

import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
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
    private final @NotNull HandlingType handlingType;

    public RemotePlanetPlayerInviteRemoveEvent(@NotNull UUID planetId,
                                               @NotNull UUID playerId,
                                               @NotNull PlanetInvite invite,
                                               @NotNull HandlingType handlingType) {
        super(planetId, playerId);
        this.invite = invite;
        this.handlingType = handlingType;
    }

    public enum HandlingType {
        REMOVE_INVITE,
        LOAD_INVITES_FOR_RECIPIENT
    }
}
