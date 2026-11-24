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
public class RemotePlanetTradeRequirement extends RemotePlanetRequirement<Integer> {
    private @Nullable Material spendMaterial;
    private @Nullable Set<Material> spendMaterials;
    private int amount;

    public RemotePlanetTradeRequirement(@NotNull String metDescription,
                                        @NotNull String notMetDescription,
                                        @NotNull List<@NotNull String> notMetActions,
                                        @Nullable Material spendMaterial,
                                        @Nullable Set<Material> spendMaterials,
                                        int amount) {
        super(metDescription, notMetDescription, notMetActions);
        this.spendMaterial = spendMaterial;
        this.spendMaterials = spendMaterials;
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
        if (spendMaterial != null) {
            return (int) object.getRemotePlanetData().getActivityStat("trade_spend:" + spendMaterial.name());
        } else if (spendMaterials != null && !spendMaterials.isEmpty()) {
            int sum = 0;
            for (Material mat : spendMaterials) {
                sum += (int) object.getRemotePlanetData().getActivityStat("trade_spend:" + mat.name());
            }
            return sum;
        }
        return (int) object.getRemotePlanetData().getActivityStat("trade_spend_total");
    }

    @Override
    public @NotNull String getCurrentValueString(@NotNull RemotePlanetRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object));
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull String> getPlaceholders() {
        return Map.of(
                "amount", String.valueOf(amount),
                "material", spendMaterial != null ? EnumUtils.getFancyName(spendMaterial) : "Items"
        );
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull Object> getTemplateMap() {
        final Map<String, Object> map = new HashMap<>();
        if (spendMaterial != null) map.put("spendMaterial", spendMaterial.name());
        map.put("amount", amount);
        return map;
    }

    @Override
    public void setTemplateValue(@NotNull String key, @NotNull Object value) {
        if (key.equals("spendMaterial")) this.spendMaterial = Material.valueOf((String) value);
        else if (key.equals("amount")) this.amount = (int) value;
    }
}
