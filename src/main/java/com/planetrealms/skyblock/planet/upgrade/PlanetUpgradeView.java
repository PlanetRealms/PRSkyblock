package com.planetrealms.skyblock.planet.upgrade;

import com.planetrealms.skyblock.planet.config.PlanetConfig;
import com.planetrealms.skyblock.planet.upgrade.impl.crops.PlanetCropsGrowthUpgradeConfig;
import com.planetrealms.skyblock.planet.upgrade.impl.generator.PlanetGeneratorCooldownUpgradeConfig;
import com.planetrealms.skyblock.planet.upgrade.impl.member.PlanetMemberLimitUpgradeConfig;
import com.planetrealms.skyblock.planet.border.PlanetBorder;

import java.util.Set;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

/**
 * Shared read-only upgrade calculations for local and remote planet data.
 * Implementations provide the configuration and stored upgrade levels.
 * Reading through this view must never modify stored levels.
 */
public interface PlanetUpgradeView {

    @NotNull PlanetConfig getPlanetConfig();

    int getUpgradeLevel(@NotNull PlanetUpgrade upgrade);

    default @NotNull PlanetUpgradeConfig<?> getUpgradeConfig(@NotNull PlanetUpgrade upgrade) {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        return switch (upgrade) {
            case MEMBER_LIMIT -> planetConfig.upgradesConfig().memberLimitUpgrades();
            case BANK_LIMIT -> planetConfig.upgradesConfig().bankLimitUpgrades();
            case CROPS_GROWTH_SPEED -> planetConfig.upgradesConfig().cropsGrowthUpgrades();
            case GENERATOR_COOLDOWN -> planetConfig.upgradesConfig().generatorCooldownUpgrades();
            case SPAWNER_TIME -> planetConfig.upgradesConfig().spawnerTimeUpgrades();
            case FISHING_TIME -> planetConfig.upgradesConfig().fishingTimeUpgrades();
            case SPAWNER_AMOUNT -> planetConfig.upgradesConfig().spawnerAmountUpgrades();
        };
    }

    default <T> @Nullable T getCurrentUpgradeInstance(@NotNull PlanetUpgrade upgrade) {
        final int currentLevel = this.getUpgradeLevel(upgrade);
        if (currentLevel == upgrade.getStartingLevel())
            return null;
        //noinspection unchecked
        return (T) this.getUpgradeConfig(upgrade).get(currentLevel);
    }

    default <T> @Nullable T getNextUpgradeInstance(@NotNull PlanetUpgrade upgrade) {
        final int currentLevel = this.getUpgradeLevel(upgrade);
        final int maxLevel = this.getUpgradeConfig(upgrade).getMaxUpgrade();
        if (currentLevel >= maxLevel)
            return null;
        //noinspection unchecked
        return (T) this.getUpgradeConfig(upgrade).get(currentLevel + 1);
    }

    /**
     * Regions owned by the planet; default only applies to config-only upgrade views.
     */
    default @Unmodifiable @NotNull Set<@NotNull String> getUnlockedRegions() {
        return Set.of(this.getPlanetConfig().regionsConfig().getStartingRegion());
    }

    /**
     * Compute the effective boundary from unlocked regionsConfig.
     */
    default @NotNull PlanetBorder getPlanetBorder() {
        return this.getPlanetConfig().regionsConfig().border(this.getUnlockedRegions());
    }

    default float getGeneratorCooldownMultiplier() {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final int generatorCooldownUpgrade = this.getUpgradeLevel(PlanetUpgrade.GENERATOR_COOLDOWN);
        final PlanetGeneratorCooldownUpgradeConfig upgradeConfig = planetConfig.upgradesConfig().generatorCooldownUpgrades();

        if (generatorCooldownUpgrade == PlanetUpgrade.GENERATOR_COOLDOWN.getStartingLevel())
            // If no upgrades have been applied, return the default cooldown multiplier
            return upgradeConfig.getDefaultCooldownMultiplier();

        return upgradeConfig.get(generatorCooldownUpgrade).cooldownMultiplier();
    }

    default float getSpawnerTimeMultiplier() {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final int spawnerTimeUpgrade = this.getUpgradeLevel(PlanetUpgrade.SPAWNER_TIME);
        final PlanetGeneratorCooldownUpgradeConfig upgradeConfig = planetConfig.upgradesConfig().generatorCooldownUpgrades();

        if (spawnerTimeUpgrade == PlanetUpgrade.SPAWNER_TIME.getStartingLevel())
            // If no upgrades have been applied, return the default cooldown multiplier
            return upgradeConfig.getDefaultCooldownMultiplier();

        return upgradeConfig.get(spawnerTimeUpgrade).cooldownMultiplier();
    }

    default int getMemberLimit() {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final PlanetMemberLimitUpgradeConfig upgradeConfig = planetConfig.upgradesConfig().memberLimitUpgrades();
        final int memberLimitUpgrade = this.getUpgradeLevel(PlanetUpgrade.MEMBER_LIMIT);

        if (memberLimitUpgrade == PlanetUpgrade.MEMBER_LIMIT.getStartingLevel())
            // If no upgrades have been applied, return the default member size limit
            return upgradeConfig.getDefaultMemberSize();

        return upgradeConfig.get(memberLimitUpgrade).maxMembers();
    }

    default int getBankLimit() {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final int bankLimitUpgrade = this.getUpgradeLevel(PlanetUpgrade.BANK_LIMIT);
        if (bankLimitUpgrade == PlanetUpgrade.BANK_LIMIT.getStartingLevel())
            // If no upgrades have been applied, return the default bank limit
            return planetConfig.upgradesConfig().bankLimitUpgrades().getDefaultBankLimit();

        return planetConfig.upgradesConfig().bankLimitUpgrades().get(bankLimitUpgrade).bankLimit();
    }

    default int getCropsGrowthTickSpeed() {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final PlanetCropsGrowthUpgradeConfig upgradeConfig = planetConfig.upgradesConfig().cropsGrowthUpgrades();
        final int cropsGrowthUpgrade = this.getUpgradeLevel(PlanetUpgrade.CROPS_GROWTH_SPEED);

        if (cropsGrowthUpgrade == PlanetUpgrade.CROPS_GROWTH_SPEED.getStartingLevel())
            // If no upgrades have been applied, return the default tick speed
            return upgradeConfig.getDefaultTickSpeed();

        return upgradeConfig.get(cropsGrowthUpgrade).tickSpeed();
    }

    default float getCropsGrowthMultiplier() {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final PlanetCropsGrowthUpgradeConfig upgradeConfig = planetConfig.upgradesConfig().cropsGrowthUpgrades();
        final int cropsGrowthUpgrade = this.getUpgradeLevel(PlanetUpgrade.CROPS_GROWTH_SPEED);

        if (cropsGrowthUpgrade == PlanetUpgrade.CROPS_GROWTH_SPEED.getStartingLevel())
            // If no upgrades have been applied, return the default growth chance
            return upgradeConfig.getDefaultGrowthMultiplier();

        return upgradeConfig.get(cropsGrowthUpgrade).growthMultiplier();
    }

    default int getFishingMinWaitTicks() {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final int fishingTimeUpgrade = this.getUpgradeLevel(PlanetUpgrade.FISHING_TIME);
        if (fishingTimeUpgrade == PlanetUpgrade.FISHING_TIME.getStartingLevel())
            // If no upgrades have been applied, return the default min wait ticks
            return planetConfig.upgradesConfig().fishingTimeUpgrades().getDefaultMinWaitTicks();

        return planetConfig.upgradesConfig().fishingTimeUpgrades().get(fishingTimeUpgrade).minWaitTicks();
    }

    default int getFishingMaxWaitTicks() {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final int fishingTimeUpgrade = this.getUpgradeLevel(PlanetUpgrade.FISHING_TIME);
        if (fishingTimeUpgrade == PlanetUpgrade.FISHING_TIME.getStartingLevel())
            // If no upgrades have been applied, return the default max wait ticks
            return planetConfig.upgradesConfig().fishingTimeUpgrades().getDefaultMaxWaitTicks();

        return planetConfig.upgradesConfig().fishingTimeUpgrades().get(fishingTimeUpgrade).maxWaitTicks();
    }

    default int getMaxSpawners() {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final int spawnerAmountUpgrade = this.getUpgradeLevel(PlanetUpgrade.SPAWNER_AMOUNT);
        if (spawnerAmountUpgrade == PlanetUpgrade.SPAWNER_AMOUNT.getStartingLevel())
            // If no upgrades have been applied, return the default max spawners
            return planetConfig.upgradesConfig().spawnerAmountUpgrades().getDefaultMaxSpawners();

        return planetConfig.upgradesConfig().spawnerAmountUpgrades().get(spawnerAmountUpgrade).maxSpawners();
    }
}
