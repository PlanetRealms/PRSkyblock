package gg.mylittleplanet.skyblock.player.remote.event.tp;

import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerEvent;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Called when a remote player should be teleported to a specific location.
 * This event is typically posted to a remote server via the {@link RemotePlayerData}
 * and handled there to perform the actual teleportation.
 */
@Getter
public class RemotePlayerTeleportEvent extends RemotePlayerEvent {
    private final @NotNull LocationData locationData;

    public RemotePlayerTeleportEvent(@NotNull UUID playerId, @NotNull LocationData locationData) {
        super(playerId);
        if (locationData.worldName() == null)
            throw new IllegalArgumentException("LocationData must have a world name");
        this.locationData = locationData;
    }
}
