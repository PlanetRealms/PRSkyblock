package com.planetrealms.skyblock.requirement.planet.impl;

import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirement;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@NotNullByDefault
public class RemotePlanetInventoryRequirement extends RemotePlanetRequirement<Integer> {
    private String key;
    private @Nullable Map<Material, Integer> items;
    private int exactAny;

    public RemotePlanetInventoryRequirement(String metDescription,
                                            String notMetDescription,
                                            List<String> notMetActions,
                                            String key,
                                            @Nullable Map<Material, Integer> items,
                                            int exactAny) {
        super(metDescription, notMetDescription, notMetActions);
        this.key = key;
        this.items = items != null ? Collections.unmodifiableMap(new HashMap<>(items)) : null;
        this.exactAny = exactAny;
    }

    @Override
    public boolean isMet(RemotePlanetRequirementContext context) {
        return this.getCurrentValue(context) >= 1;
    }

    @Override
    public float getProgress(RemotePlanetRequirementContext object) {
        return this.isMet(object) ? 1.0f : 0.0f;
    }

    @Override
    public Integer getCurrentValue(RemotePlanetRequirementContext object) {
        return object.getRemotePlanetData().getActivities().hasCompletedInventory(key) ? 1 : 0;
    }

    @Override
    public String getCurrentValueString(RemotePlanetRequirementContext object) {
        return this.isMet(object) ? "1" : "0";
    }

    @Override
    public Map<String, String> getPlaceholders() {
        return Map.of(
                "key", key,
                "amount", "1"
        );
    }

    @Override
    public Map<String, Object> getTemplateMap() {
        return Map.of("key", key);
    }

    @Override
    public void setTemplateValue(String key, Object value) {
        if (key.equals("key")) this.key = (String) value;
    }
}
