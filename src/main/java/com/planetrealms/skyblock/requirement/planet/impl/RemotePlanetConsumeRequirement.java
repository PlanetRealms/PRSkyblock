package com.planetrealms.skyblock.requirement.planet.impl;

import com.planetrealms.commons.utils.EnumUtils;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirement;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.Getter;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public class RemotePlanetConsumeRequirement extends RemotePlanetRequirement<Integer> {
    private @Nullable Material material;
    private boolean distinctFoods;
    private int amount;

    public RemotePlanetConsumeRequirement(@NotNull String metDescription,
                                          @NotNull String notMetDescription,
                                          @NotNull List<@NotNull String> notMetActions,
                                          @Nullable Material material,
                                          boolean distinctFoods,
                                          int amount) {
        super(metDescription, notMetDescription, notMetActions);
        this.material = material;
        this.distinctFoods = distinctFoods;
        this.amount = amount;
    }

    public String getStatKey() {
        if (distinctFoods) {
            return "consume:distinct_foods";
        } else if (material != null) {
            return "consume:" + material.name();
        }
        return "consume_total";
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
                "material", material != null ? EnumUtils.getFancyName(material) : "Foods"
        );
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull Object> getTemplateMap() {
        final Map<String, Object> map = new HashMap<>();
        if (material != null) map.put("material", material.name());
        map.put("distinctFoods", distinctFoods);
        map.put("amount", amount);
        return map;
    }

    @Override
    public void setTemplateValue(@NotNull String key, @NotNull Object value) {
        if (key.equals("material")) this.material = Material.valueOf((String) value);
        else if (key.equals("distinctFoods")) this.distinctFoods = (boolean) value;
        else if (key.equals("amount")) this.amount = (int) value;
    }
}
