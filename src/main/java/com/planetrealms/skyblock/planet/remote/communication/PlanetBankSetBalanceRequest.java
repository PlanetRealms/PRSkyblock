package com.planetrealms.skyblock.planet.remote.communication;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * Event fired when a planet's bank balance is set remotely.
 */
@Getter
public class PlanetBankSetBalanceRequest extends PlanetRPCRequest<Boolean> {
    private final long amount;

    public PlanetBankSetBalanceRequest(@NotNull UUID planetId, long amount) {
        super(planetId);
        this.amount = amount;
    }

    @Override
    public @NotNull Type getResponseType() {
        return Boolean.class;
    }
}
