package com.planetrealms.skyblock.requirement.planet.impl;

import com.planetrealms.commons.utils.EnumUtils;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirement;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.Getter;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public class RemotePlanetShearRequirement extends RemotePlanetRequirement<Integer> {
    private EntityType entity;
    private @Nullable String variant;
    private int amount;

    public RemotePlanetShearRequirement(@NotNull String metDescription,
                                        @NotNull String notMetDescription,
                                        @NotNull List<@NotNull String> notMetActions,
                                        @NotNull EntityType entity,
                                        @Nullable String variant,
                                        int amount) {
        super(metDescription, notMetDescription, notMetActions);
        this.entity = entity;
        this.variant = variant;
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
        final String key = variant != null
                ? "shear:" + entity.name() + ":" + variant
                : "shear:" + entity.name();
        return (int) object.getRemotePlanetData().getActivityStat(key);
    }

    @Override
    public @NotNull String getCurrentValueString(@NotNull RemotePlanetRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object));
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull String> getPlaceholders() {
        return Map.of(
                "amount", String.valueOf(amount),
                "entity", EnumUtils.getFancyName(entity)
        );
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull Object> getTemplateMap() {
        final Map<String, Object> map = new HashMap<>();
        map.put("entity", entity.name());
        if (variant != null) map.put("variant", variant);
        map.put("amount", amount);
        return map;
    }

    @Override
    public void setTemplateValue(@NotNull String key, @NotNull Object value) {
        if (key.equals("entity")) this.entity = EntityType.valueOf((String) value);
        else if (key.equals("variant")) this.variant = (String) value;
        else if (key.equals("amount")) this.amount = (int) value;
    }
}
