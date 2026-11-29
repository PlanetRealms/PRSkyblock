package com.planetrealms.skyblock.requirement.planet.impl;

import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirement;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;
import java.util.Map;

@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@NotNullByDefault
public class RemotePlanetDurationRequirement extends RemotePlanetRequirement<Double> {
    private String condition;
    private double amount;

    public RemotePlanetDurationRequirement(String metDescription,
                                           String notMetDescription,
                                           List<String> notMetActions,
                                           String condition,
                                           double amount) {
        super(metDescription, notMetDescription, notMetActions);
        this.condition = condition;
        this.amount = amount;
    }

    @Override
    public boolean isMet(RemotePlanetRequirementContext context) {
        return this.getCurrentValue(context) >= amount;
    }

    @Override
    public float getProgress(RemotePlanetRequirementContext object) {
        if (amount <= 0) return 1.0f;
        return Math.min(1.0f, (float) (this.getCurrentValue(object) / amount));
    }

    @Override
    public Double getCurrentValue(RemotePlanetRequirementContext object) {
        return (double) object.getRemotePlanetData().getActivities().getDuration(condition);
    }

    @Override
    public String getCurrentValueString(RemotePlanetRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object).intValue());
    }

    @Override
    public Map<String, String> getPlaceholders() {
        return Map.of(
                "condition", condition,
                "amount", String.valueOf((int) amount)
        );
    }

    @Override
    public Map<String, Object> getTemplateMap() {
        return Map.of(
                "condition", condition,
                "amount", amount
        );
    }

    @Override
    public void setTemplateValue(String key, Object value) {
        if (key.equals("condition")) this.condition = (String) value;
        else if (key.equals("amount")) this.amount = ((Number) value).doubleValue();
    }
}
