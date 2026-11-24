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
public class RemotePlanetBlockPlaceRequirement extends RemotePlanetRequirement<Integer> {
    private @Nullable Material material;
    private @Nullable Set<Material> materials;
    private @Nullable Integer x;
    private @Nullable Integer y;
    private @Nullable Integer z;
    private int amount;

    public RemotePlanetBlockPlaceRequirement(@NotNull String metDescription,
                                            @NotNull String notMetDescription,
                                            @NotNull List<@NotNull String> notMetActions,
                                            @Nullable Material material,
                                            @Nullable Set<Material> materials,
                                            @Nullable Integer x,
                                            @Nullable Integer y,
                                            @Nullable Integer z,
                                            int amount) {
        super(metDescription, notMetDescription, notMetActions);
        this.material = material;
        this.materials = materials;
        this.x = x;
        this.y = y;
        this.z = z;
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
        if (material != null && x != null && y != null && z != null) {
            return (int) object.getRemotePlanetData().getActivityStat("place:" + material.name() + ":" + x + "," + y + "," + z);
        } else if (material != null) {
            return (int) object.getRemotePlanetData().getActivityStat("place:" + material.name());
        } else if (materials != null && !materials.isEmpty()) {
            int sum = 0;
            for (Material mat : materials) {
                sum += (int) object.getRemotePlanetData().getActivityStat("place:" + mat.name());
            }
            return sum;
        }
        return (int) object.getRemotePlanetData().getActivityStat("place_total");
    }

    @Override
    public @NotNull String getCurrentValueString(@NotNull RemotePlanetRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object));
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull String> getPlaceholders() {
        return Map.of(
                "amount", String.valueOf(amount),
                "material", material != null ? EnumUtils.getFancyName(material) : "Blocks"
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
