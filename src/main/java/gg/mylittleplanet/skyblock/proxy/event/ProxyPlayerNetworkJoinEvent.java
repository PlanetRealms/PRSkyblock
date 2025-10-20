package gg.mylittleplanet.skyblock.proxy.event;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event sent to subservers when a player joins the network.
 */
@Getter
public class ProxyPlayerNetworkJoinEvent extends ProxyPlayerConnectionEvent {

    public ProxyPlayerNetworkJoinEvent(@NotNull UUID playerId, @NotNull String playerName) {
        super(playerId, playerName);
    }

    @Override
    public @NotNull String getEventId() {
        return "player_network_join";
    }
}
