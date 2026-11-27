package com.planetrealms.skyblock.requirement.planet.impl;

import com.planetrealms.commons.utils.EnumUtils;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirement;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;
import java.util.Map;

@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@NotNullByDefault
public class RemotePlanetDamageRequirement extends RemotePlanetRequirement<Integer> {
    private DamageCause cause;
    private double health;
    private int amount;

    public RemotePlanetDamageRequirement(String metDescription,
                                         String notMetDescription,
                                         List<String> notMetActions,
                                         DamageCause cause,
                                         double health,
                                         int amount) {
        super(metDescription, notMetDescription, notMetActions);
        this.cause = cause;
        this.health = health;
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
        return object.getRemotePlanetData().getActivities().getDamage(cause, health <= 1.0);
    }

    @Override
    public String getCurrentValueString(RemotePlanetRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object));
    }

    @Override
    public Map<String, String> getPlaceholders() {
        return Map.of(
                "amount", String.valueOf(amount),
                "cause", EnumUtils.getFancyName(cause)
        );
    }

    @Override
    public Map<String, Object> getTemplateMap() {
        return Map.of(
                "cause", cause.name(),
                "health", health,
                "amount", amount
        );
    }

    @Override
    public void setTemplateValue(String key, Object value) {
        if (key.equals("cause")) this.cause = DamageCause.valueOf((String) value);
        else if (key.equals("health")) this.health = ((Number) value).doubleValue();
        else if (key.equals("amount")) this.amount = (int) value;
    }
}
