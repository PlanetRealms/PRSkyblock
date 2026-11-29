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
public class RemotePlanetTradeRequirement extends RemotePlanetRequirement<Integer> {
    private @Nullable Material spendMaterial;
    private @Nullable Set<Material> spendMaterials;
    private int amount;

    public RemotePlanetTradeRequirement(String metDescription,
                                        String notMetDescription,
                                        List<String> notMetActions,
                                        @Nullable Material spendMaterial,
                                        @Nullable Set<Material> spendMaterials,
                                        int amount) {
        super(metDescription, notMetDescription, notMetActions);
        this.spendMaterial = spendMaterial;
        this.spendMaterials = spendMaterials;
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
        return object.getRemotePlanetData().getActivities().getTradeSpent(spendMaterial, spendMaterials);
    }

    @Override
    public String getCurrentValueString(RemotePlanetRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object));
    }

    @Override
    public Map<String, String> getPlaceholders() {
        return Map.of(
                "amount", String.valueOf(amount),
                "material", spendMaterial != null ? EnumUtils.getFancyName(spendMaterial) : "Items"
        );
    }

    @Override
    public Map<String, Object> getTemplateMap() {
        final Map<String, Object> map = new HashMap<>();
        if (spendMaterial != null) map.put("spendMaterial", spendMaterial.name());
        map.put("amount", amount);
        return map;
    }

    @Override
    public void setTemplateValue(String key, Object value) {
        if (key.equals("spendMaterial")) this.spendMaterial = Material.valueOf((String) value);
        else if (key.equals("amount")) this.amount = (int) value;
    }
}
