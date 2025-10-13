package gg.mylittleplanet.skyblock.requirement.player.impl;

import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.requirement.player.PlayerRequirement;
import gg.mylittleplanet.skyblock.requirement.player.PlayerRequirementContext;
import gg.mylittleplanet.toolkit.utils.EnumUtils;
import lombok.Getter;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

@Getter
public class PlayerEconomyRequirement extends PlayerRequirement<Long> {
    private @NotNull MLPEconomyType economyType;
    private long amount;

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

    @Override
    public @NotNull List<@NotNull TagResolver> getTagResolvers() {
        return List.of(
                Placeholder.parsed("economy_type", EnumUtils.getFancyName(economyType)),
                Placeholder.parsed("amount", amount + "")
        );
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull Object> getTemplateMap() {
        return Map.of(
                "economyType", economyType.name(),
                "amount", amount
        );
    }

    @Override
    public void setTemplateValue(@NotNull String key, @NotNull Object value) {
        switch (key) {
            case "economyType" -> this.economyType = MLPEconomyType.valueOf((String) value);
            case "amount" -> this.amount = (long) value;
        }
    }
}
