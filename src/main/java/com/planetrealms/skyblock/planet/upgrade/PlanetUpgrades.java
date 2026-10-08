package com.planetrealms.skyblock.planet.upgrade;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.morphia.annotations.Transient;
import com.planetrealms.skyblock.planet.config.PlanetConfig;
import lombok.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.HashMap;
import java.util.Map;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Persistent upgrade storage owned by {@link com.planetrealms.skyblock.planet.data.PlanetData}.
 * This object must not be exposed from PlanetData: its upgrade operation changes state.
 * Upgrade calculations are supplied by {@link PlanetUpgradeView}.
 */
@Entity
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
@ToString
public final class PlanetUpgrades implements PlanetUpgradeView {
    private final @NotNull HashMap<@NotNull PlanetUpgrade, @NotNull Integer> upgradesMap = new HashMap<>();

    // this is used for storing requirement progress. Uses the indexes defined on the config.
    // cuz we can't get when a requirement progress changes, so a task is used instead.
    // to prevent broadcasting the same progress twice, this is needed
    @Getter
    private final @NotNull HashMap<@NotNull Integer, @NotNull Float> levelProgress = new HashMap<>();
    
    // Set after loading by PlanetData
    @Setter
    // is not mapped in mongo but will be serialized for json purposes. Thus why the annotation from morphia is used
    // and not just transient keyword
    @Transient
    private @NotNull String templateName;

    @Unmodifiable
    public @NotNull Map<@NotNull PlanetUpgrade, @NotNull Integer> getUpgradesMap() {
        return Map.copyOf(this.upgradesMap);
    }

    public int getUpgradeLevel(@NotNull final PlanetUpgrade upgrade) {
        return this.upgradesMap.getOrDefault(upgrade, upgrade.getStartingLevel());
    }

    /**
     * Internal mutation operation. Only PlanetData should invoke this method.
     * It validates against the configured maximum level.
     */
    public boolean upgrade(@NotNull final PlanetUpgrade upgrade) {
        final int currentLevel = this.getUpgradeLevel(upgrade);
        final int maxLevel = this.getUpgradeConfig(upgrade).getMaxUpgrade();

        if (currentLevel >= maxLevel) return false;

        this.upgradesMap.put(upgrade, currentLevel + 1);
        return true;
    }

    @Override
    public @NotNull PlanetConfig getPlanetConfig() {
        return INSTANCE.getPlanetConfigManager().getOrThrow(
            this.templateName,
            () -> new IllegalStateException("Planet config not found for template world: " + this.templateName)
        );
    }
}
