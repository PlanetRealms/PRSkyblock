package com.planetrealms.skyblock.requirement.planet.impl;

import com.planetrealms.commons.utils.EnumUtils;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirement;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@NotNullByDefault
public class RemotePlanetBlockBreakRequirement extends RemotePlanetRequirement<Integer> {
    private @Nullable Material material;
    private @Nullable Set<Material> materials;
    private @Nullable String tool;
    private boolean silkTouch;
    private @Nullable String effect;
    private int amount;

    public RemotePlanetBlockBreakRequirement(String metDescription,
                                            String notMetDescription,
                                            List<String> notMetActions,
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
        return object.getRemotePlanetData().getActivities().getBlockBreaks(material, materials, tool, silkTouch, effect);
    }

    @Override
    public String getCurrentValueString(RemotePlanetRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object));
    }

    @Override
    public Map<String, String> getPlaceholders() {
        return Map.of(
                "amount", String.valueOf(amount),
                "material", material != null ? EnumUtils.getFancyName(material) : "Blocks"
        );
    }

    @Override
    public Map<String, Object> getTemplateMap() {
        final Map<String, Object> map = new HashMap<>();
        if (material != null) map.put("material", material.name());
        map.put("amount", amount);
        return map;
    }

    @Override
    public void setTemplateValue(String key, Object value) {
        if (key.equals("material")) this.material = Material.valueOf((String) value);
        else if (key.equals("amount")) this.amount = (int) value;
    }
}
