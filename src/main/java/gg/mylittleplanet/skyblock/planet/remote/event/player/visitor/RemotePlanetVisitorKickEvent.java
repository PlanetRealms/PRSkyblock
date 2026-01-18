package gg.mylittleplanet.skyblock.planet.remote.event.player.visitor;

import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a visitor is kicked from a remote planet.
 * This event is used to notify the system that a player has been kicked from a specific remote planet world.
 */
@Getter
public class RemotePlanetVisitorKickEvent extends RemotePlanetPlayerEvent {
    private final @NotNull UUID kickedVisitorId;

    public RemotePlanetVisitorKickEvent(@NotNull UUID planetId,
                                        @NotNull UUID playerId,
                                        @NotNull UUID kickedVisitorId) {
        super(planetId, playerId);
        this.kickedVisitorId = kickedVisitorId;
    }
}
