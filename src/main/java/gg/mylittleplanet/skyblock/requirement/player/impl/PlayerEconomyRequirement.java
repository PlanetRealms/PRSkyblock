package gg.mylittleplanet.skyblock.requirement.player.impl;

import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.requirement.player.PlayerRequirement;
import gg.mylittleplanet.skyblock.requirement.player.PlayerRequirementContext;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@Getter
public class PlayerEconomyRequirement extends PlayerRequirement<Long> {
    private final @NotNull MLPEconomyType economyType;
    private final long amount;

    public PlayerEconomyRequirement(@NotNull String metDescription,
                                    @NotNull String notMetDescription,
                                    @NotNull List<@NotNull String> notMetActions,
                                    @NotNull MLPEconomyType economyType,
                                    long amount
    ) {
        super(metDescription, notMetDescription, notMetActions);
        this.economyType = economyType;
        this.amount = amount;
    }

    @Override
    public boolean isMet(@NotNull PlayerRequirementContext context) {
        final long balance = economyType.getBalance(context.getPlayer().getPlayerId());
        return balance >= amount;
    }

    @Override
    public float getProgress(@NotNull PlayerRequirementContext object) {
        final long balance = economyType.getBalance(object.getPlayer().getPlayerId());
        if (amount <= 0)
            return 1.0f;

        return Math.min(1.0f, (float) balance / amount);
    }

    @Override
    public @Nullable Long getCurrentValue(@NotNull PlayerRequirementContext object) {
        return economyType.getBalance(object.getPlayer().getPlayerId());
    }

    @Override
    public @NotNull String getCurrentValueString(@NotNull PlayerRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object));
    }
}
