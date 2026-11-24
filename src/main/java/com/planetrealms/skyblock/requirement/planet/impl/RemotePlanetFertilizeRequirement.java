package com.planetrealms.skyblock.requirement.planet.impl;

import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirement;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public class RemotePlanetFertilizeRequirement extends RemotePlanetRequirement<Integer> {
    private @Nullable String region;
    private int amount;

    public RemotePlanetFertilizeRequirement(@NotNull String metDescription,
                                            @NotNull String notMetDescription,
                                            @NotNull List<@NotNull String> notMetActions,
                                            @Nullable String region,
                                            int amount) {
        super(metDescription, notMetDescription, notMetActions);
        this.region = region;
        this.amount = amount;
    }

    public String getStatKey() {
        return region != null ? "fertilize:" + region : "fertilize";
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
        if (region != null) map.put("region", region);
        map.put("amount", amount);
        return map;
    }

    @Override
    public void setTemplateValue(@NotNull String key, @NotNull Object value) {
        if (key.equals("region")) this.region = (String) value;
        else if (key.equals("amount")) this.amount = (int) value;
    }
}
