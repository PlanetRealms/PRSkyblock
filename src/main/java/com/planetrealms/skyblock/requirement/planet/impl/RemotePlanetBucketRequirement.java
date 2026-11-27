package com.planetrealms.skyblock.requirement.planet.impl;

import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirement;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@NotNullByDefault
public class RemotePlanetBucketRequirement extends RemotePlanetRequirement<Integer> {
    private @Nullable EntityType entity;
    private @Nullable Material material;
    private boolean distinctVariants;
    private int amount;

    public RemotePlanetBucketRequirement(String metDescription,
                                         String notMetDescription,
                                         List<String> notMetActions,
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

    @Override
    public boolean isMet(RemotePlanetRequirementContext context) {
        return this.getCurrentValue(context) >= amount;
    }

    @Override
    public float getProgress(RemotePlanetRequirementContext object) {
        if (amount <= 0) return 1.0f;
        return Math.min(1.0f, (float) this.getCurrentValue(object) / amount);
    }

    @Override
    public Integer getCurrentValue(RemotePlanetRequirementContext object) {
        return object.getRemotePlanetData().getActivities().getBucketEntities(entity, distinctVariants);
    }

    @Override
    public String getCurrentValueString(RemotePlanetRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object));
    }

    @Override
    public Map<String, String> getPlaceholders() {
        return Map.of("amount", String.valueOf(amount));
    }

    @Override
    public Map<String, Object> getTemplateMap() {
        final Map<String, Object> map = new HashMap<>();
        if (entity != null) map.put("entity", entity.name());
        if (material != null) map.put("material", material.name());
        map.put("distinctVariants", distinctVariants);
        map.put("amount", amount);
        return map;
    }

    @Override
    public void setTemplateValue(String key, Object value) {
        if (key.equals("entity")) this.entity = EntityType.valueOf((String) value);
        else if (key.equals("material")) this.material = Material.valueOf((String) value);
        else if (key.equals("distinctVariants")) this.distinctVariants = (boolean) value;
        else if (key.equals("amount")) this.amount = (int) value;
    }
}
