package gg.mylittleplanet.skyblock.requirement.planet.impl;

import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirement;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.Getter;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

@Getter
public class RemotePlanetBankBalanceRequirement extends RemotePlanetRequirement<Long> {
    private long balance;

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

    @Override
    public float getProgress(@NotNull RemotePlanetRequirementContext object) {
        final long currentBalance = object.getRemotePlanetData().getBankBalance();
        if (balance <= 0)
            return 1.0f;

        return Math.min(1.0f, (float) currentBalance / balance);
    }

    @Override
    public @Nullable Long getCurrentValue(@NotNull RemotePlanetRequirementContext object) {
        return object.getRemotePlanetData().getBankBalance();
    }

    @Override
    public @NotNull String getCurrentValueString(@NotNull RemotePlanetRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object));
    }

    @Override
    public @NotNull List<@NotNull TagResolver> getTagResolvers() {
        return List.of(
                Placeholder.parsed("balance", balance + "")
        );
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull Object> getTemplateMap() {
        return Map.of(
                "balance", this.balance
        );
    }

    @Override
    public void setTemplateValue(@NotNull String key, @NotNull Object value) {
        if (key.equals("balance"))
            this.balance = (long) value;
    }
}
