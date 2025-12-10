package gg.mylittleplanet.skyblock.planet.remote.event;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * This event is called from a remote server when they need a planet loaded.
 */
@Getter
public class ForwardPlanetLoadEvent extends RemotePlanetEvent {
    // This is used for adding the player ID to online members.
    // Not always used, therefore can be null.
    private final @Nullable UUID playerId;

    public ForwardPlanetLoadEvent(@NotNull UUID planetId, @Nullable UUID playerId) {
        super(planetId);
        this.playerId = playerId;
    }
}
