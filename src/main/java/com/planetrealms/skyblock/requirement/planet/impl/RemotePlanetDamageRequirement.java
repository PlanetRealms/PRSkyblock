package com.planetrealms.skyblock.requirement.planet.impl;

import com.planetrealms.commons.utils.EnumUtils;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirement;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.Getter;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public class RemotePlanetDamageRequirement extends RemotePlanetRequirement<Integer> {
    private DamageCause cause;
    private double health;
    private int amount;

    public RemotePlanetDamageRequirement(@NotNull String metDescription,
                                         @NotNull String notMetDescription,
                                         @NotNull List<@NotNull String> notMetActions,
                                         @NotNull DamageCause cause,
                                         double health,
                                         int amount) {
        super(metDescription, notMetDescription, notMetActions);
        this.cause = cause;
        this.health = health;
        this.amount = amount;
    }

    public String getStatKey() {
        return "damage:" + cause.name() + ":" + (health <= 1.0 ? "HALF_HEART" : health);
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
        return (int) object.getRemotePlanetData().getActivityStat(getStatKey());
    }

    @Override
    public @NotNull String getCurrentValueString(@NotNull RemotePlanetRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object));
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull String> getPlaceholders() {
        return Map.of(
                "amount", String.valueOf(amount),
                "cause", EnumUtils.getFancyName(cause)
        );
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull Object> getTemplateMap() {
        return Map.of(
                "cause", cause.name(),
                "health", health,
                "amount", amount
        );
    }

    @Override
    public void setTemplateValue(@NotNull String key, @NotNull Object value) {
        if (key.equals("cause")) this.cause = DamageCause.valueOf((String) value);
        else if (key.equals("health")) this.health = ((Number) value).doubleValue();
        else if (key.equals("amount")) this.amount = (int) value;
    }
}
