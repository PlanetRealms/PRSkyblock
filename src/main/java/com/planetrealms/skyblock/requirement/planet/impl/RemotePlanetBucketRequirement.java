package com.planetrealms.skyblock.requirement.planet.impl;

import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirement;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public class RemotePlanetBucketRequirement extends RemotePlanetRequirement<Integer> {
    private @Nullable EntityType entity;
    private @Nullable Material material;
    private boolean distinctVariants;
    private int amount;

    public RemotePlanetBucketRequirement(@NotNull String metDescription,
                                         @NotNull String notMetDescription,
                                         @NotNull List<@NotNull String> notMetActions,
                                         @Nullable EntityType entity,
                                         @Nullable Material material,
                                         boolean distinctVariants,
                                         int amount) {
        super(metDescription, notMetDescription, notMetActions);
        this.entity = entity;
        this.material = material;
        this.distinctVariants = distinctVariants;
        this.amount = amount;
    }

    public String getStatKey() {
        if (distinctVariants) {
            return "bucket:" + (entity != null ? entity.name() : "ANY") + ":distinct_variants";
        } else if (material != null) {
            return "bucket:mat:" + material.name();
        }
        return "bucket:" + (entity != null ? entity.name() : "ANY");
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
        return Map.of("amount", String.valueOf(amount));
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull Object> getTemplateMap() {
        final Map<String, Object> map = new HashMap<>();
        if (entity != null) map.put("entity", entity.name());
        if (material != null) map.put("material", material.name());
        map.put("distinctVariants", distinctVariants);
        map.put("amount", amount);
        return map;
    }

    @Override
    public void setTemplateValue(@NotNull String key, @NotNull Object value) {
        if (key.equals("entity")) this.entity = EntityType.valueOf((String) value);
        else if (key.equals("material")) this.material = Material.valueOf((String) value);
        else if (key.equals("distinctVariants")) this.distinctVariants = (boolean) value;
        else if (key.equals("amount")) this.amount = (int) value;
    }
}
