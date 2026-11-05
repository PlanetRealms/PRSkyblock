package com.planetrealms.skyblock.planet.remote.communication;

import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * Event fired when a planet's bank balance is set remotely.
 */
@Getter
@NotNullByDefault
public class PlanetBankSetBalanceRequest extends PlanetRequest<Boolean> {
    private final long amount;

    public PlanetBankSetBalanceRequest(UUID planetId, long amount) {
        super(planetId);
        this.amount = amount;
    }

    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
