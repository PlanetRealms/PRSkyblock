package gg.mylittleplanet.skyblock.player.remote.event;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Represents an event that is triggered when a player joins the network.
 * This is not called when player just switches servers.
 */
@Getter
public class RemotePlayerNetworkJoinEvent extends RemotePlayerEvent {
    private final @NotNull String playerName;
    private final @Nullable UUID memberPlanet;

    public RemotePlayerNetworkJoinEvent(@NotNull UUID playerId,
                                        @NotNull String playerName,
                                        @Nullable UUID memberPlanet) {
        super(playerId);
        this.playerName = playerName;
        this.memberPlanet = memberPlanet;
    }
}
