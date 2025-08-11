package gg.mylittleplanet.skyblock.requirement.player.impl;

import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.requirement.player.PlayerRequirement;
import gg.mylittleplanet.skyblock.requirement.player.PlayerRequirementContext;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Getter
public class PlayerEconomyRequirement extends PlayerRequirement {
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
}
