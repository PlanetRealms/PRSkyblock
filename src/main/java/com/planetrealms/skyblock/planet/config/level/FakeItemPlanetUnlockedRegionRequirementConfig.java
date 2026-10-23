package com.planetrealms.skyblock.planet.config.level; 

import com.planetrealms.skyblock.item.fake.BaseFakeItemModificationConfig;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;

@Getter
@NotNullByDefault
public final class FakeItemPlanetUnlockedRegionRequirementConfig extends BaseFakeItemModificationConfig {
    private final List<String> unlockedLore;
    private final List<String> lockedLore;

    public FakeItemPlanetUnlockedRegionRequirementConfig(boolean enabled,
                                                         EnumSet<Material> blacklistedMaterials,
                                                         HashSet<NamespacedKey> blacklistedNbt,
                                                         HashSet<NamespacedKey> requiredNbt,
                                                         EnumSet<Material> whitelistedMaterials,
                                                         List<String> unlockedLore,
                                                         List<String> lockedLore) {
        super(enabled, blacklistedMaterials, blacklistedNbt, requiredNbt, whitelistedMaterials);
        this.unlockedLore = unlockedLore;
        this.lockedLore = lockedLore;
    }
}
