package gg.mylittleplanet.skyblock.requirement.planet.impl;

import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirement;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Getter
public class RemotePlanetBankBalanceRequirement extends RemotePlanetRequirement {
    private final long balance;

    public RemotePlanetBankBalanceRequirement(@NotNull String metDescription,
                                              @NotNull String notMetDescription,
                                              @NotNull List<@NotNull String> notMetActions,
                                              long balance) {
        super(metDescription, notMetDescription, notMetActions);
        this.balance = balance;
    }

    @Override
    public boolean isMet(@NotNull RemotePlanetRequirementContext context) {
        final long currentBalance = context.getRemotePlanetData().getBankBalance();
        return currentBalance >= balance;
    }
}
