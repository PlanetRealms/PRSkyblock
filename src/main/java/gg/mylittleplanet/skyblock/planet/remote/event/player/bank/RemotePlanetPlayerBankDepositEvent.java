package gg.mylittleplanet.skyblock.planet.remote.event.player.bank;

import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player deposits money into the planet's bank on a remote planet.
 * This event is used to notify the system that a player has deposited a specific amount of money
 * into the planet's bank.
 */
@Getter
public class RemotePlanetPlayerBankDepositEvent extends RemotePlanetPlayerEvent {
    // The server the planet is currently loaded on
    private final @NotNull String remoteServer;
    private final long amount;

    public RemotePlanetPlayerBankDepositEvent(@NotNull UUID planetId,
                                              @NotNull UUID playerId,
                                              long amount,
                                              @NotNull String remoteServer) {
        super(planetId, playerId);
        this.amount = amount;
        this.remoteServer = remoteServer;
    }
}
