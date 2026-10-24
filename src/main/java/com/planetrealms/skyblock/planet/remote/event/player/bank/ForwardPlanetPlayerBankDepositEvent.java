package com.planetrealms.skyblock.planet.remote.event.player.bank;

import com.planetrealms.skyblock.planet.remote.event.player.ForwardPlanetPlayerRPCEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * Event triggered when a player deposits money into the planet's bank on a remote planet.
 * This event is used to notify the system that a player has deposited a specific amount of money
 * into the planet's bank.
 */
@Getter
public class ForwardPlanetPlayerBankDepositEvent extends ForwardPlanetPlayerRPCEvent<Boolean> {
    private final long amount;

    public ForwardPlanetPlayerBankDepositEvent(@NotNull UUID planetId,
                                              @NotNull UUID playerId,
                                              long amount) {
        super(planetId, playerId);
        this.amount = amount;
    }


    @Override
    public @NotNull Type getResponseType() {
        return Boolean.class;
    }
}
