package com.planetrealms.skyblock.requirement.planet.impl;

import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirement;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public class RemotePlanetSmithRequirement extends RemotePlanetRequirement<Integer> {
    private boolean distinctTrims;
    private int amount;

    public RemotePlanetSmithRequirement(@NotNull String metDescription,
                                        @NotNull String notMetDescription,
                                        @NotNull List<@NotNull String> notMetActions,
                                        boolean distinctTrims,
                                        int amount) {
        super(metDescription, notMetDescription, notMetActions);
        this.distinctTrims = distinctTrims;
        this.amount = amount;
    }

    @Override
    public boolean isMet(@NotNull RemotePlanetRequirementContext context) {
        return this.getCurrentValue(context) >= amount;
    }

    @Override
    public float getProgress(@NotNull RemotePlanetRequirementContext object) {
        if (amount <= 0) return 1.0f;
        return Math.min(1.0f, (float) this.getCurrentValue(object) / amount);
    }

    @Override
    public @NotNull Integer getCurrentValue(@NotNull RemotePlanetRequirementContext object) {
        final String key = distinctTrims ? "smith:distinct_trims" : "smith_total";
        return (int) object.getRemotePlanetData().getActivityStat(key);
    }

    @Override
    public @NotNull String getCurrentValueString(@NotNull RemotePlanetRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object));
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull String> getPlaceholders() {
        return Map.of("amount", String.valueOf(amount));
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull Object> getTemplateMap() {
        return Map.of(
                "distinctTrims", distinctTrims,
                "amount", amount
        );
    }

    @Override
    public void setTemplateValue(@NotNull String key, @NotNull Object value) {
        if (key.equals("distinctTrims")) this.distinctTrims = (boolean) value;
        else if (key.equals("amount")) this.amount = (int) value;
    }
}
