package com.planetrealms.skyblock.planet.region;

import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.requirement.ActionRequirement;
import com.planetrealms.skyblock.planet.upgrade.impl.level.PlanetLevelUpgrade;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;
import java.util.Set;

/** One immutable region, its outgoing progression links and unlock requirements. */
public record PlanetRegion(
        @NotNull PlanetBorder border,
        @Unmodifiable @NotNull Set<String> unlocks,
        @Unmodifiable @NotNull List<@NotNull ActionRequirement> requirements,
        @Nullable PlanetLevelUpgrade levelUpgrade,
        @NotNull String borderText
) {
    
    // FIXME configurable. We can just make this configurable for each region.
    /** MiniMessage template, with <region> replaced by the styled display name. */
    public static final String DEFAULT_BORDER_TEXT = "<yellow><bold><region><newline><gray>Click to open menu";

    public PlanetRegion(@NotNull PlanetBorder border, @NotNull Set<String> unlocks,
                        @NotNull List<@NotNull ActionRequirement> requirements,
                        @Nullable PlanetLevelUpgrade levelUpgrade) {
        this(border, unlocks, requirements, levelUpgrade, DEFAULT_BORDER_TEXT);
    }
    public PlanetRegion(@NotNull PlanetBorder border, @NotNull Set<String> unlocks,
                        @NotNull List<@NotNull ActionRequirement> requirements) {
        this(border, unlocks, requirements, null, DEFAULT_BORDER_TEXT);
    }

    public PlanetRegion {
        unlocks = Set.copyOf(unlocks);
        requirements = List.copyOf(requirements);
        if (borderText.isBlank())
            throw new IllegalArgumentException("Region borderText cannot be blank");
    }
}
