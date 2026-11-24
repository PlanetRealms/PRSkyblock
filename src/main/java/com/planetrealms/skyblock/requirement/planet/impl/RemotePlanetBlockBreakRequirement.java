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
public class RemotePlanetBlockBreakRequirement extends RemotePlanetRequirement<Integer> {
    private @Nullable Material material;
    private @Nullable Set<Material> materials;
    private @Nullable String tool;
    private boolean silkTouch;
    private @Nullable String effect;
    private int amount;

    public RemotePlanetBlockBreakRequirement(@NotNull String metDescription,
                                            @NotNull String notMetDescription,
                                            @NotNull List<@NotNull String> notMetActions,
                                            @Nullable Material material,
                                            @Nullable Set<Material> materials,
                                            @Nullable String tool,
                                            boolean silkTouch,
                                            @Nullable String effect,
                                            int amount) {
        super(metDescription, notMetDescription, notMetActions);
        this.material = material;
        this.materials = materials;
        this.tool = tool;
        this.silkTouch = silkTouch;
        this.effect = effect;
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
        if (silkTouch && material != null) {
            return (int) object.getRemotePlanetData().getActivityStat("break:silk_touch:" + material.name());
        }
        if (effect != null && material != null) {
            return (int) object.getRemotePlanetData().getActivityStat("break:effect:" + effect.toLowerCase() + ":" + material.name());
        }
        if ("sword".equalsIgnoreCase(tool) && material != null) {
            return (int) object.getRemotePlanetData().getActivityStat("break:sword:" + material.name());
        }
        if ("shears".equalsIgnoreCase(tool)) {
            return (int) object.getRemotePlanetData().getActivityStat("break:shears:leaves");
        }
        if (material != null) {
            return (int) object.getRemotePlanetData().getActivityStat("break:" + material.name());
        }
        if (materials != null && !materials.isEmpty()) {
            int sum = 0;
            for (Material mat : materials) {
                sum += (int) object.getRemotePlanetData().getActivityStat("break:" + mat.name());
            }
            return sum;
        }
        return (int) object.getRemotePlanetData().getActivityStat("break_total");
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
