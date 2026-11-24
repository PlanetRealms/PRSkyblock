package com.planetrealms.skyblock.requirement.planet.impl;

import com.planetrealms.commons.utils.EnumUtils;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirement;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.Getter;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

@Getter
public class RemotePlanetMountDeathRequirement extends RemotePlanetRequirement<Integer> {
    private EntityType entity;
    private DamageCause cause;
    private int amount;

    public RemotePlanetMountDeathRequirement(@NotNull String metDescription,
                                            @NotNull String notMetDescription,
                                            @NotNull List<@NotNull String> notMetActions,
                                            @NotNull EntityType entity,
                                            @NotNull DamageCause cause,
                                            int amount) {
        super(metDescription, notMetDescription, notMetActions);
        this.entity = entity;
        this.cause = cause;
        this.amount = amount;
    }

    public String getStatKey() {
        return "mount_death:" + entity.name() + ":" + cause.name();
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
                "entity", EnumUtils.getFancyName(entity),
                "cause", EnumUtils.getFancyName(cause)
        );
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull Object> getTemplateMap() {
        return Map.of(
                "entity", entity.name(),
                "cause", cause.name(),
                "amount", amount
        );
    }

    @Override
    public void setTemplateValue(@NotNull String key, @NotNull Object value) {
        if (key.equals("entity")) this.entity = EntityType.valueOf((String) value);
        else if (key.equals("cause")) this.cause = DamageCause.valueOf((String) value);
        else if (key.equals("amount")) this.amount = (int) value;
    }
}
