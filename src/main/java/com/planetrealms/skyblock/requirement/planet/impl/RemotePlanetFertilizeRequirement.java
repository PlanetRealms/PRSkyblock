package com.planetrealms.skyblock.requirement.planet.impl;

import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirement;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@NotNullByDefault
public class RemotePlanetFertilizeRequirement extends RemotePlanetRequirement<Integer> {
    private @Nullable String region;
    private int amount;

    public RemotePlanetFertilizeRequirement(String metDescription,
                                            String notMetDescription,
                                            List<String> notMetActions,
                                            @Nullable String region,
                                            int amount) {
        super(metDescription, notMetDescription, notMetActions);
        this.region = region;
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
        return object.getRemotePlanetData().getActivities().getFertilizes(region);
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
        if (region != null) map.put("region", region);
        map.put("amount", amount);
        return map;
    }

    @Override
    public void setTemplateValue(String key, Object value) {
        if (key.equals("region")) this.region = (String) value;
        else if (key.equals("amount")) this.amount = (int) value;
    }
}
