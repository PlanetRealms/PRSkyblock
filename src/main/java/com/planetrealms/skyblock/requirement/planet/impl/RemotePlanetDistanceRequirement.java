package com.planetrealms.skyblock.requirement.planet.impl;

import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirement;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@NotNullByDefault
public class RemotePlanetDistanceRequirement extends RemotePlanetRequirement<Double> {
    private @Nullable EntityType vehicle;
    private @Nullable String movement;
    private @Nullable Material surface;
    private boolean continuous;
    private double amount;

    public RemotePlanetDistanceRequirement(String metDescription,
                                           String notMetDescription,
                                           List<String> notMetActions,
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

    @Override
    public boolean isMet(RemotePlanetRequirementContext context) {
        return this.getCurrentValue(context) >= amount;
    }

    @Override
    public float getProgress(RemotePlanetRequirementContext object) {
        if (amount <= 0) return 1.0f;
        return Math.min(1.0f, (float) (this.getCurrentValue(object) / amount));
    }

    @Override
    public Double getCurrentValue(RemotePlanetRequirementContext object) {
        final boolean swimming = "SWIMMING".equalsIgnoreCase(movement);
        final boolean onIce = surface != null && surface.name().contains("ICE");
        return (double) object.getRemotePlanetData().getActivities().getDistance(vehicle, swimming, onIce, continuous);
    }

    @Override
    public String getCurrentValueString(RemotePlanetRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object).intValue());
    }

    @Override
    public Map<String, String> getPlaceholders() {
        return Map.of(
                "amount", String.valueOf((int) amount)
        );
    }

    @Override
    public Map<String, Object> getTemplateMap() {
        final Map<String, Object> map = new HashMap<>();
        if (vehicle != null) map.put("vehicle", vehicle.name());
        if (movement != null) map.put("movement", movement);
        if (surface != null) map.put("surface", surface.name());
        map.put("continuous", continuous);
        map.put("amount", amount);
        return map;
    }

    @Override
    public void setTemplateValue(String key, Object value) {
        if (key.equals("vehicle")) this.vehicle = EntityType.valueOf((String) value);
        else if (key.equals("movement")) this.movement = (String) value;
        else if (key.equals("surface")) this.surface = Material.valueOf((String) value);
        else if (key.equals("continuous")) this.continuous = (boolean) value;
        else if (key.equals("amount")) this.amount = ((Number) value).doubleValue();
    }
}
