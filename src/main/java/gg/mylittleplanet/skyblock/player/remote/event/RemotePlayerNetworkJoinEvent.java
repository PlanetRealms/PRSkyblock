package gg.mylittleplanet.skyblock.player.remote.event;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;

/**
 * Represents an event that is triggered when a player joins the network.
 * This is not called when player just switches servers.
 */
@Getter
public class RemotePlayerNetworkJoinEvent extends RemotePlayerEvent {
    private final @NotNull String playerName;
    private final @NotNull List<@NotNull UUID> memberPlanets;

    public RemotePlayerNetworkJoinEvent(@NotNull UUID playerId,
                                        @NotNull String playerName,
                                        @NotNull List<@NotNull UUID> memberPlanets) {
        super(playerId);
        this.playerName = playerName;
        this.memberPlanets = memberPlanets;
    }
}
