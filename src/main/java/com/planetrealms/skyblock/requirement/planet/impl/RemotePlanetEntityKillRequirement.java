package com.planetrealms.skyblock.requirement.planet.impl;

import com.planetrealms.commons.utils.EnumUtils;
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
public class RemotePlanetEntityKillRequirement extends RemotePlanetRequirement<Integer> {
    private @Nullable EntityType entity;
    private @Nullable Material weapon;
    private boolean bareHands;
    private int amount;

    public RemotePlanetEntityKillRequirement(@NotNull String metDescription,
                                             @NotNull String notMetDescription,
                                             @NotNull List<@NotNull String> notMetActions,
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

    public String getStatKey() {
        return "kill:" + (entity != null ? entity.name() : "ANY") + ":" + (bareHands ? "BARE_HANDS" : (weapon != null ? weapon.name() : "ANY"));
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
        return (int) object.getRemotePlanetData().getActivityStat(getStatKey());
    }

    @Override
    public @NotNull String getCurrentValueString(@NotNull RemotePlanetRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object));
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull String> getPlaceholders() {
        return Map.of(
                "amount", String.valueOf(amount),
                "entity", entity != null ? EnumUtils.getFancyName(entity) : "Mobs"
        );
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull Object> getTemplateMap() {
        final Map<String, Object> map = new HashMap<>();
        if (entity != null) map.put("entity", entity.name());
        if (weapon != null) map.put("weapon", weapon.name());
        map.put("bareHands", bareHands);
        map.put("amount", amount);
        return map;
    }

    @Override
    public void setTemplateValue(@NotNull String key, @NotNull Object value) {
        if (key.equals("entity")) this.entity = EntityType.valueOf((String) value);
        else if (key.equals("weapon")) this.weapon = Material.valueOf((String) value);
        else if (key.equals("bareHands")) this.bareHands = (boolean) value;
        else if (key.equals("amount")) this.amount = (int) value;
    }
}
