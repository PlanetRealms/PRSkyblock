package gg.mylittleplanet.skyblock.planet.remote.event.player.member;

import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player is kicked from a remote planet.
 * This event is used to notify the system that a player has been removed from a specific remote planet.
 */
@Getter
public class RemotePlanetMemberKickEvent extends RemotePlanetPlayerEvent {
    private final @NotNull UUID kickedPlayerId;
    private final @NotNull HandlingType handlingType;

    public RemotePlanetMemberKickEvent(@NotNull UUID planetId,
                                       @NotNull UUID playerId,
                                       @NotNull UUID kickedPlayerId,
                                       @NotNull HandlingType handlingType) {
        super(planetId, playerId);
        this.kickedPlayerId = kickedPlayerId;
        this.handlingType = handlingType;
    }

    public enum HandlingType {
        PLAYER,
        PLANET
    }
}
