package gg.mylittleplanet.skyblock.planet.upgrade;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.skyblock.planet.config.PlanetConfig;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.crops.PlanetCropsGrowthUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.generator.PlanetGeneratorCooldownUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.member.PlanetMemberLimitUpgradeConfig;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.bukkit.util.BoundingBox;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;

@Entity
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class PlanetUpgrades {
    private final @NotNull HashMap<@NotNull PlanetUpgrade, @NotNull Integer> upgrades = new HashMap<>();

    // should be embedded by morphia. FIXME TEST! will most likely need to be done postLoad manually
    private transient @NotNull PlanetData planetData;

    public int getUpgradeLevel(@NotNull PlanetUpgrade upgrade) {
        return this.upgrades.computeIfAbsent(upgrade, k -> 0);
    }

    public @NotNull PlanetUpgradeConfig<?> getUpgradeConfig(@NotNull PlanetUpgrade upgrade) {
        final PlanetConfig planetConfig = planetData.getPlanetConfig();
        return switch (upgrade) {
            case SIZE -> planetConfig.upgrades().sizeUpgrades();
            case MEMBER_LIMIT -> planetConfig.upgrades().memberLimitUpgrades();
            case BANK_LIMIT -> planetConfig.upgrades().bankLimitUpgrades();
            case CROPS_GROWTH_SPEED -> planetConfig.upgrades().cropsGrowthUpgrades();
            case GENERATOR_COOLDOWN -> planetConfig.upgrades().generatorCooldownUpgrades();
            case SPAWNER_TIME -> planetConfig.upgrades().spawnerTimeUpgrades();
            case FISHING_TIME -> planetConfig.upgrades().fishingTimeUpgrades();
        };
    }

    public <T> @Nullable T getCurrentUpgradeInstance(@NotNull PlanetUpgrade upgrade) {
        final int currentLevel = this.getUpgradeLevel(upgrade);
        if (currentLevel == 0)
            return null;
        //noinspection unchecked
        return (T) this.getUpgradeConfig(upgrade).get(currentLevel);
    }

    public <T> @Nullable T getNextUpgradeInstance(@NotNull PlanetUpgrade upgrade) {
        final int currentLevel = this.getUpgradeLevel(upgrade);
        final int maxLevel = this.getUpgradeConfig(upgrade).getMaxUpgrade();
        if (currentLevel >= maxLevel)
            return null;
        //noinspection unchecked
        return (T) this.getUpgradeConfig(upgrade).get(currentLevel + 1);
    }

    // FIXME actually use boolean
    public boolean upgrade(@NotNull PlanetUpgrade upgrade) {
        final int currentLevel = this.getUpgradeLevel(upgrade);
        final int maxLevel = this.getUpgradeConfig(upgrade).getMaxUpgrade();

        if (currentLevel >= maxLevel)
            // Already at max level
            return false;

        this.upgrades.put(upgrade, currentLevel + 1);
        return true;
    }

    public @NotNull BoundingBox getPlanetBoundary() {
        final PlanetConfig planetConfig = planetData.getPlanetConfig();
        final int sizeUpgrade = this.getUpgradeLevel(PlanetUpgrade.SIZE);
        if (sizeUpgrade == 0)
            return planetConfig.defaultBoundingBox().clone();
        return planetConfig.upgrades().sizeUpgrades().get(sizeUpgrade).boundingBox().clone();
    }

    public float getGeneratorCooldownMultiplier() {
        final PlanetConfig planetConfig = planetData.getPlanetConfig();
        final int generatorCooldownUpgrade = this.getUpgradeLevel(PlanetUpgrade.GENERATOR_COOLDOWN);
        final PlanetGeneratorCooldownUpgradeConfig upgradeConfig = planetConfig.upgrades().generatorCooldownUpgrades();

        if (generatorCooldownUpgrade == 0)
            // If no upgrades have been applied, return the default cooldown multiplier
            return upgradeConfig.getDefaultCooldownMultiplier();

        return upgradeConfig.get(generatorCooldownUpgrade).cooldownMultiplier();
    }

    public float getSpawnerTimeMultiplier() {
        final PlanetConfig planetConfig = planetData.getPlanetConfig();
        final int spawnerTimeUpgrade = this.getUpgradeLevel(PlanetUpgrade.SPAWNER_TIME);
        final PlanetGeneratorCooldownUpgradeConfig upgradeConfig = planetConfig.upgrades().generatorCooldownUpgrades();

        if (spawnerTimeUpgrade == 0)
            // If no upgrades have been applied, return the default cooldown multiplier
            return upgradeConfig.getDefaultCooldownMultiplier();

        return upgradeConfig.get(spawnerTimeUpgrade).cooldownMultiplier();
    }

    public int getMemberLimit() {
        final PlanetConfig planetConfig = planetData.getPlanetConfig();
        final PlanetMemberLimitUpgradeConfig upgradeConfig = planetConfig.upgrades().memberLimitUpgrades();
        final int memberLimitUpgrade = this.getUpgradeLevel(PlanetUpgrade.MEMBER_LIMIT);

        if (memberLimitUpgrade == 0)
            // If no upgrades have been applied, return the default member size limit
            return upgradeConfig.getDefaultMemberSize();

        return upgradeConfig.get(memberLimitUpgrade).maxMembers();
    }

    public int getBankLimit() {
        final PlanetConfig planetConfig = planetData.getPlanetConfig();
        final int bankLimitUpgrade = this.getUpgradeLevel(PlanetUpgrade.BANK_LIMIT);
        return planetConfig.upgrades().bankLimitUpgrades().get(bankLimitUpgrade).bankLimit();
    }

    public int getCropsGrowthTickSpeed() {
        final PlanetConfig planetConfig = planetData.getPlanetConfig();
        final PlanetCropsGrowthUpgradeConfig upgradeConfig = planetConfig.upgrades().cropsGrowthUpgrades();
        final int cropsGrowthUpgrade = this.getUpgradeLevel(PlanetUpgrade.CROPS_GROWTH_SPEED);

        if (cropsGrowthUpgrade == 0)
            // If no upgrades have been applied, return the default tick speed
            return upgradeConfig.getDefaultTickSpeed();

        return upgradeConfig.get(cropsGrowthUpgrade).tickSpeed();
    }

    public float getCropsGrowthMultiplier() {
        final PlanetConfig planetConfig = planetData.getPlanetConfig();
        final PlanetCropsGrowthUpgradeConfig upgradeConfig = planetConfig.upgrades().cropsGrowthUpgrades();
        final int cropsGrowthUpgrade = this.getUpgradeLevel(PlanetUpgrade.CROPS_GROWTH_SPEED);

        if (cropsGrowthUpgrade == 0)
            // If no upgrades have been applied, return the default growth chance
            return upgradeConfig.getDefaultGrowthMultiplier();

        return upgradeConfig.get(cropsGrowthUpgrade).growthMultiplier();
    }
}
