package gg.mylittleplanet.skyblock.planet.remote.event;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event fired when a planet's bank balance is set remotely.
 */
@Getter
public class RemotePlanetBankSetBalanceEvent extends RemotePlanetEvent {
    private final long amount;

    public RemotePlanetBankSetBalanceEvent(@NotNull UUID planetId, long amount) {
        super(planetId);
        this.amount = amount;
    }
}
