package com.planetrealms.skyblock.requirement.planet.impl;

import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirement;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

@Getter
public class RemotePlanetDurationRequirement extends RemotePlanetRequirement<Double> {
    private String condition;
    private double amount;

    public RemotePlanetDurationRequirement(@NotNull String metDescription,
                                           @NotNull String notMetDescription,
                                           @NotNull List<@NotNull String> notMetActions,
                                           @NotNull String condition,
                                           double amount) {
        super(metDescription, notMetDescription, notMetActions);
        this.condition = condition;
        this.amount = amount;
    }

    @Override
    public boolean isMet(@NotNull RemotePlanetRequirementContext context) {
        return this.getCurrentValue(context) >= amount;
    }

    @Override
    public float getProgress(@NotNull RemotePlanetRequirementContext object) {
        if (amount <= 0) return 1.0f;
        return Math.min(1.0f, (float) (this.getCurrentValue(object) / amount));
    }

    @Override
    public @NotNull Double getCurrentValue(@NotNull RemotePlanetRequirementContext object) {
        return (double) object.getRemotePlanetData().getActivityStat("duration:" + condition);
    }

    @Override
    public @NotNull String getCurrentValueString(@NotNull RemotePlanetRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object).intValue());
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull String> getPlaceholders() {
        return Map.of(
                "condition", condition,
                "amount", String.valueOf((int) amount)
        );
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull Object> getTemplateMap() {
        return Map.of(
                "condition", condition,
                "amount", amount
        );
    }

    @Override
    public void setTemplateValue(@NotNull String key, @NotNull Object value) {
        if (key.equals("condition")) this.condition = (String) value;
        else if (key.equals("amount")) this.amount = ((Number) value).doubleValue();
    }
}
