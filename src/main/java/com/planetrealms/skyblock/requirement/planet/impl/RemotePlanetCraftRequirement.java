package com.planetrealms.skyblock.requirement.planet.impl;

import com.planetrealms.commons.utils.EnumUtils;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirement;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.bukkit.Material;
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
public class RemotePlanetCraftRequirement extends RemotePlanetRequirement<Integer> {
    private @Nullable Material material;
    private @Nullable Set<Material> materials;
    private boolean distinct;
    private int amount;

    public RemotePlanetCraftRequirement(String metDescription,
                                        String notMetDescription,
                                        List<String> notMetActions,
                                        @Nullable Material material,
                                        @Nullable Set<Material> materials,
                                        int amount) {
        this(metDescription, notMetDescription, notMetActions, material, materials, false, amount);
    }

    public RemotePlanetCraftRequirement(String metDescription,
                                        String notMetDescription,
                                        List<String> notMetActions,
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
        return object.getRemotePlanetData().getActivities().getCrafted(material, materials, distinct);
    }

    @Override
    public String getCurrentValueString(RemotePlanetRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object));
    }

    @Override
    public Map<String, String> getPlaceholders() {
        return Map.of(
                "amount", String.valueOf(amount),
                "material", material != null ? EnumUtils.getFancyName(material) : "Items"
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
