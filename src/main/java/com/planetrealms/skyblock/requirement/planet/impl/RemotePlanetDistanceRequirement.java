package com.planetrealms.skyblock.requirement.planet.impl;

import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirement;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public class RemotePlanetDistanceRequirement extends RemotePlanetRequirement<Double> {
    private @Nullable EntityType vehicle;
    private @Nullable String movement;
    private @Nullable Material surface;
    private boolean continuous;
    private double amount;

    public RemotePlanetDistanceRequirement(@NotNull String metDescription,
                                           @NotNull String notMetDescription,
                                           @NotNull List<@NotNull String> notMetActions,
                                           @Nullable EntityType vehicle,
                                           @Nullable String movement,
                                           @Nullable Material surface,
                                           boolean continuous,
                                           double amount) {
        super(metDescription, notMetDescription, notMetActions);
        this.vehicle = vehicle;
        this.movement = movement;
        this.surface = surface;
        this.continuous = continuous;
        this.amount = amount;
    }

    public String getStatKey() {
        if (continuous) {
            return "distance_continuous:" + (vehicle != null ? vehicle.name() : (surface != null ? surface.name() : (movement != null ? movement : "total")));
        }
        return "distance:" + (vehicle != null ? vehicle.name() : (surface != null ? surface.name() : (movement != null ? movement : "total")));
    }

    @Override
    public boolean isMet(@NotNull RemotePlanetRequirementContext context) {
        return this.getCurrentValue(context) >= amount;
    }

    @Override
    public float getProgress(@NotNull RemotePlanetRequirementContext object) {
        if (amount <= 0) return 1.0f;
        return Math.min(1.0f, (float) (this.getCurrentValue(object) / amount));
    }

    @Override
    public @NotNull Double getCurrentValue(@NotNull RemotePlanetRequirementContext object) {
        return (double) object.getRemotePlanetData().getActivityStat(getStatKey());
    }

    @Override
    public @NotNull String getCurrentValueString(@NotNull RemotePlanetRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object).intValue());
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull String> getPlaceholders() {
        return Map.of(
                "amount", String.valueOf((int) amount)
        );
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull Object> getTemplateMap() {
        final Map<String, Object> map = new HashMap<>();
        if (vehicle != null) map.put("vehicle", vehicle.name());
        if (movement != null) map.put("movement", movement);
        if (surface != null) map.put("surface", surface.name());
        map.put("continuous", continuous);
        map.put("amount", amount);
        return map;
    }

    @Override
    public void setTemplateValue(@NotNull String key, @NotNull Object value) {
        if (key.equals("vehicle")) this.vehicle = EntityType.valueOf((String) value);
        else if (key.equals("movement")) this.movement = (String) value;
        else if (key.equals("surface")) this.surface = Material.valueOf((String) value);
        else if (key.equals("continuous")) this.continuous = (boolean) value;
        else if (key.equals("amount")) this.amount = ((Number) value).doubleValue();
    }
}
