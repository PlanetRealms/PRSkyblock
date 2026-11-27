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
public class RemotePlanetSmithRequirement extends RemotePlanetRequirement<Integer> {
    private boolean distinctTrims;
    private int amount;

    public RemotePlanetSmithRequirement(String metDescription,
                                        String notMetDescription,
                                        List<String> notMetActions,
                                        boolean distinctTrims,
                                        int amount) {
        super(metDescription, notMetDescription, notMetActions);
        this.distinctTrims = distinctTrims;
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
        return object.getRemotePlanetData().getActivities().getSmiths(distinctTrims);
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
        return Map.of(
                "distinctTrims", distinctTrims,
                "amount", amount
        );
    }

    @Override
    public void setTemplateValue(String key, Object value) {
        if (key.equals("distinctTrims")) this.distinctTrims = (boolean) value;
        else if (key.equals("amount")) this.amount = (int) value;
    }
}
