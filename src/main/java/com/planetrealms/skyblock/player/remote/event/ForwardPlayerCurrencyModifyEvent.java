package com.planetrealms.skyblock.player.remote.event;

import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.economy.context.EconomyContext;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * Represents an event that is triggered when currency is updated on a remote server.
 */
@Getter
public class ForwardPlayerCurrencyModifyEvent extends ForwardPlayerRPCEvent<Boolean> {
    private final @NotNull PREconomyType economyType;
    private final @NotNull EconomyContext context;
    private final long previousValue;
    private final long newValue;

    public ForwardPlayerCurrencyModifyEvent(@NotNull UUID playerId, @NotNull PREconomyType economyType, @NotNull EconomyContext context, long previousValue, long newValue) {
        super(playerId);
        this.economyType = economyType;
        this.context = context;
        this.previousValue = previousValue;
        this.newValue = newValue;
    }

    @Override
    public @NotNull Type getResponseType() {
        return Boolean.class;
    }
}
