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
import java.util.Set;

@Getter
public class RemotePlanetCraftRequirement extends RemotePlanetRequirement<Integer> {
    private @Nullable Material material;
    private @Nullable Set<Material> materials;
    private boolean distinct;
    private int amount;

    public RemotePlanetCraftRequirement(@NotNull String metDescription,
                                        @NotNull String notMetDescription,
                                        @NotNull List<@NotNull String> notMetActions,
                                        @Nullable Material material,
                                        @Nullable Set<Material> materials,
                                        int amount) {
        this(metDescription, notMetDescription, notMetActions, material, materials, false, amount);
    }

    public RemotePlanetCraftRequirement(@NotNull String metDescription,
                                        @NotNull String notMetDescription,
                                        @NotNull List<@NotNull String> notMetActions,
                                        @Nullable Material material,
                                        @Nullable Set<Material> materials,
                                        boolean distinct,
                                        int amount) {
        super(metDescription, notMetDescription, notMetActions);
        this.material = material;
        this.materials = materials;
        this.distinct = distinct;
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
        if (material != null) {
            return (int) object.getRemotePlanetData().getActivityStat("craft:" + material.name());
        } else if (materials != null && !materials.isEmpty()) {
            if (distinct) {
                int count = 0;
                for (Material mat : materials) {
                    if (object.getRemotePlanetData().getActivityStat("craft:" + mat.name()) > 0) {
                        count++;
                    }
                }
                return count;
            }
            int sum = 0;
            for (Material mat : materials) {
                sum += (int) object.getRemotePlanetData().getActivityStat("craft:" + mat.name());
            }
            return sum;
        }
        return (int) object.getRemotePlanetData().getActivityStat("craft_total");
    }

    @Override
    public @NotNull String getCurrentValueString(@NotNull RemotePlanetRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object));
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull String> getPlaceholders() {
        return Map.of(
                "amount", String.valueOf(amount),
                "material", material != null ? EnumUtils.getFancyName(material) : "Items"
        );
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull Object> getTemplateMap() {
        final Map<String, Object> map = new HashMap<>();
        if (material != null) map.put("material", material.name());
        map.put("amount", amount);
        return map;
    }

    @Override
    public void setTemplateValue(@NotNull String key, @NotNull Object value) {
        if (key.equals("material")) this.material = Material.valueOf((String) value);
        else if (key.equals("amount")) this.amount = (int) value;
    }
}
