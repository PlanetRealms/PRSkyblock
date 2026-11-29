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
public final class RemotePlanetRegionUnlockPointsRequirement extends RemotePlanetRequirement<Integer> {
    private int amount;

    public RemotePlanetRegionUnlockPointsRequirement(
            String metDescription,
            String notMetDescription,
            List<String> notMetActions,
            int amount
    ) {
        super(metDescription, notMetDescription, notMetActions);
        this.amount = amount;
    }

    @Override
    public boolean isMet(RemotePlanetRequirementContext context) {
        return context.getRemotePlanetData().getRegionUnlockPoints() >= amount;
    }

    @Override
    public float getProgress(RemotePlanetRequirementContext context) {
        return amount <= 0
                ? 1f
                : Math.min(
                        1f,
                        (float) context.getRemotePlanetData().getRegionUnlockPoints() / amount
                );
    }

    @Override
    public Integer getCurrentValue(RemotePlanetRequirementContext context) {
        return context.getRemotePlanetData().getRegionUnlockPoints();
    }

    @Override
    public String getCurrentValueString(RemotePlanetRequirementContext context) {
        return Integer.toString(this.getCurrentValue(context));
    }

    @Override
    public Map<String, String> getPlaceholders() {
        return Map.of("amount", Integer.toString(amount));
    }

    @Override
    public Map<String, Object> getTemplateMap() {
        return Map.of("amount", amount);
    }

    @Override
    public void setTemplateValue(String key, Object value) {
        if (key.equals("amount"))
            this.amount = ((Number) value).intValue();
    }
}
