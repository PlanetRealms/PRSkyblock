package gg.mylittleplanet.skyblock.planet.config.level;  // Adjust package

import gg.mylittleplanet.skyblock.item.fake.BaseFakeItemModificationConfig;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;

@Getter
public final class FakeItemPlanetLevelRequirementConfig extends BaseFakeItemModificationConfig {
    private final @NotNull List<@NotNull String> lockedLore;

    public FakeItemPlanetLevelRequirementConfig(boolean enabled,
                                                @NotNull EnumSet<@NotNull Material> blacklistedMaterials,
                                                @NotNull HashSet<@NotNull NamespacedKey> blacklistedNbt,
                                                @NotNull HashSet<@NotNull NamespacedKey> requiredNbt,
                                                @NotNull EnumSet<@NotNull Material> whitelistedMaterials,
                                                @NotNull List<@NotNull String> lockedLore) {
        super(enabled, blacklistedMaterials, blacklistedNbt, requiredNbt, whitelistedMaterials);
        this.lockedLore = lockedLore;
    }
}
