package com.planetrealms.skyblock.requirement.planet.impl;

import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirement;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.Getter;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public class RemotePlanetInventoryRequirement extends RemotePlanetRequirement<Integer> {
    private String key;
    private @Nullable Map<Material, Integer> items;
    private int exactAny;

    public RemotePlanetInventoryRequirement(@NotNull String metDescription,
                                            @NotNull String notMetDescription,
                                            @NotNull List<@NotNull String> notMetActions,
                                            @NotNull String key,
                                            @Nullable Map<Material, Integer> items,
                                            int exactAny) {
        super(metDescription, notMetDescription, notMetActions);
        this.key = key;
        this.items = items != null ? Collections.unmodifiableMap(new HashMap<>(items)) : null;
        this.exactAny = exactAny;
    }

    @Override
    public boolean isMet(@NotNull RemotePlanetRequirementContext context) {
        return this.getCurrentValue(context) >= 1;
    }

    @Override
    public float getProgress(@NotNull RemotePlanetRequirementContext object) {
        return this.isMet(object) ? 1.0f : 0.0f;
    }

    @Override
    public @NotNull Integer getCurrentValue(@NotNull RemotePlanetRequirementContext object) {
        return (int) object.getRemotePlanetData().getActivityStat("inv:" + key);
    }

    @Override
    public @NotNull String getCurrentValueString(@NotNull RemotePlanetRequirementContext object) {
        return this.isMet(object) ? "1" : "0";
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull String> getPlaceholders() {
        return Map.of(
                "key", key,
                "amount", "1"
        );
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull Object> getTemplateMap() {
        return Map.of("key", key);
    }

    @Override
    public void setTemplateValue(@NotNull String key, @NotNull Object value) {
        if (key.equals("key")) this.key = (String) value;
    }
}
