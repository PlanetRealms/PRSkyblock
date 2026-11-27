package com.planetrealms.skyblock.requirement.planet.impl;

import com.planetrealms.commons.utils.EnumUtils;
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
public class RemotePlanetEntityKillRequirement extends RemotePlanetRequirement<Integer> {
    private @Nullable EntityType entity;
    private @Nullable Material weapon;
    private boolean bareHands;
    private int amount;

    public RemotePlanetEntityKillRequirement(String metDescription,
                                             String notMetDescription,
                                             List<String> notMetActions,
                                             @Nullable EntityType entity,
                                             @Nullable Material weapon,
                                             boolean bareHands,
                                             int amount) {
        super(metDescription, notMetDescription, notMetActions);
        this.entity = entity;
        this.weapon = weapon;
        this.bareHands = bareHands;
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
        return object.getRemotePlanetData().getActivities().getKills(entity, weapon, bareHands);
    }

    @Override
    public String getCurrentValueString(RemotePlanetRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object));
    }

    @Override
    public Map<String, String> getPlaceholders() {
        return Map.of(
                "amount", String.valueOf(amount),
                "entity", entity != null ? EnumUtils.getFancyName(entity) : "Mobs"
        );
    }

    @Override
    public Map<String, Object> getTemplateMap() {
        final Map<String, Object> map = new HashMap<>();
        if (entity != null) map.put("entity", entity.name());
        if (weapon != null) map.put("weapon", weapon.name());
        map.put("bareHands", bareHands);
        map.put("amount", amount);
        return map;
    }

    @Override
    public void setTemplateValue(String key, Object value) {
        if (key.equals("entity")) this.entity = EntityType.valueOf((String) value);
        else if (key.equals("weapon")) this.weapon = Material.valueOf((String) value);
        else if (key.equals("bareHands")) this.bareHands = (boolean) value;
        else if (key.equals("amount")) this.amount = (int) value;
    }
}
