package com.planetrealms.skyblock.planet.config.level; 

import com.planetrealms.skyblock.item.fake.BaseFakeItemModificationConfig;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;

@Getter
public final class FakeItemPlanetUnlockedRegionRequirementConfig extends BaseFakeItemModificationConfig {
    private final @NotNull List<@NotNull String> unlockedLore;
    private final @NotNull List<@NotNull String> lockedLore;

    public FakeItemPlanetUnlockedRegionRequirementConfig(boolean enabled,
                                                         @NotNull EnumSet<@NotNull Material> blacklistedMaterials,
                                                         @NotNull HashSet<@NotNull NamespacedKey> blacklistedNbt,
                                                         @NotNull HashSet<@NotNull NamespacedKey> requiredNbt,
                                                         @NotNull EnumSet<@NotNull Material> whitelistedMaterials,
                                                         @NotNull List<@NotNull String> unlockedLore,
                                                         @NotNull List<@NotNull String> lockedLore) {
        super(enabled, blacklistedMaterials, blacklistedNbt, requiredNbt, whitelistedMaterials);
        this.unlockedLore = unlockedLore;
        this.lockedLore = lockedLore;
    }
}
