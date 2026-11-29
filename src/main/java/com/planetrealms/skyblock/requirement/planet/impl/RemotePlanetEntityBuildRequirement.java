package com.planetrealms.skyblock.requirement.planet.impl;

import com.planetrealms.commons.utils.EnumUtils;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirement;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;
import java.util.Map;

@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@NotNullByDefault
public class RemotePlanetEntityBuildRequirement extends RemotePlanetRequirement<Integer> {
    private EntityType entity;
    private int amount;

    public RemotePlanetEntityBuildRequirement(String metDescription,
                                              String notMetDescription,
                                              List<String> notMetActions,
                                              EntityType entity,
                                              int amount) {
        super(metDescription, notMetDescription, notMetActions);
        this.entity = entity;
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
        return object.getRemotePlanetData().getActivities().getEntityBuilds(entity);
    }

    @Override
    public String getCurrentValueString(RemotePlanetRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object));
    }

    @Override
    public Map<String, String> getPlaceholders() {
        return Map.of(
                "amount", String.valueOf(amount),
                "entity", EnumUtils.getFancyName(entity)
        );
    }

    @Override
    public Map<String, Object> getTemplateMap() {
        return Map.of(
                "entity", entity.name(),
                "amount", amount
        );
    }

    @Override
    public void setTemplateValue(String key, Object value) {
        if (key.equals("entity")) this.entity = EntityType.valueOf((String) value);
        else if (key.equals("amount")) this.amount = (int) value;
    }
}
