package gg.mylittleplanet.skyblock.planet.upgrade;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.morphia.annotations.Transient;
import gg.mylittleplanet.skyblock.planet.config.PlanetConfig;
import gg.mylittleplanet.skyblock.planet.config.PlanetConfigManager;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.crops.PlanetCropsGrowthUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.generator.PlanetGeneratorCooldownUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.member.PlanetMemberLimitUpgradeConfig;
import lombok.*;
import org.bukkit.util.BoundingBox;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Entity
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
@ToString
public final class PlanetUpgrades {
    private final @NotNull HashMap<@NotNull PlanetUpgrade, @NotNull Integer> upgrades = new HashMap<>();
    // this is used for storing requirement progress. Uses the indexes defined on the config.
    // cuz we can't get when a requirement progress changes, so a task is used instead.
    // to prevent broadcasting the same progress twice, this is needed
    @Getter
    private final @NotNull HashMap<@NotNull Integer, @NotNull Float> lastLevelProgress = new HashMap<>();
    // is set on post load in PlanetData
    @Setter
    // is not mapped in mongo but will be serialized for json purposes. Thus why the annotation from morphia is used
    // and not just transient keyword
    @Transient
    private @NotNull String templateName;

    public @NotNull PlanetConfig getPlanetConfig() {
        final PlanetConfigManager planetConfigManager = INSTANCE.getPlanetConfigManager();

        return planetConfigManager.getOrThrow(
                templateName,
                () -> new IllegalStateException("Planet config not found for template world: " + templateName)
        );
    }

    public int getUpgradeLevel(@NotNull PlanetUpgrade upgrade) {
        return this.upgrades.computeIfAbsent(upgrade, k -> upgrade.getStartingLevel());
    }

    public @NotNull PlanetUpgradeConfig<?> getUpgradeConfig(@NotNull PlanetUpgrade upgrade) {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        return switch (upgrade) {
            case LEVEL -> planetConfig.upgrades().levelUpgrades();
            case MEMBER_LIMIT -> planetConfig.upgrades().memberLimitUpgrades();
            case BANK_LIMIT -> planetConfig.upgrades().bankLimitUpgrades();
            case CROPS_GROWTH_SPEED -> planetConfig.upgrades().cropsGrowthUpgrades();
            case GENERATOR_COOLDOWN -> planetConfig.upgrades().generatorCooldownUpgrades();
            case SPAWNER_TIME -> planetConfig.upgrades().spawnerTimeUpgrades();
            case FISHING_TIME -> planetConfig.upgrades().fishingTimeUpgrades();
            case SPAWNER_AMOUNT -> planetConfig.upgrades().spawnerAmountUpgrades();
        };
    }

    public <T> @Nullable T getCurrentUpgradeInstance(@NotNull PlanetUpgrade upgrade) {
        final int currentLevel = this.getUpgradeLevel(upgrade);
        if (currentLevel == upgrade.getStartingLevel())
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
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final int levelUpgrade = this.getUpgradeLevel(PlanetUpgrade.LEVEL);
        if (levelUpgrade == PlanetUpgrade.LEVEL.getStartingLevel())
            return planetConfig.defaultBoundingBox().clone();
        return planetConfig.upgrades().levelUpgrades().get(levelUpgrade).boundingBox().clone();
    }

    public float getGeneratorCooldownMultiplier() {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final int generatorCooldownUpgrade = this.getUpgradeLevel(PlanetUpgrade.GENERATOR_COOLDOWN);
        final PlanetGeneratorCooldownUpgradeConfig upgradeConfig = planetConfig.upgrades().generatorCooldownUpgrades();

        if (generatorCooldownUpgrade == PlanetUpgrade.GENERATOR_COOLDOWN.getStartingLevel())
            // If no upgrades have been applied, return the default cooldown multiplier
            return upgradeConfig.getDefaultCooldownMultiplier();

        return upgradeConfig.get(generatorCooldownUpgrade).cooldownMultiplier();
    }

    public float getSpawnerTimeMultiplier() {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final int spawnerTimeUpgrade = this.getUpgradeLevel(PlanetUpgrade.SPAWNER_TIME);
        final PlanetGeneratorCooldownUpgradeConfig upgradeConfig = planetConfig.upgrades().generatorCooldownUpgrades();

        if (spawnerTimeUpgrade == PlanetUpgrade.SPAWNER_TIME.getStartingLevel())
            // If no upgrades have been applied, return the default cooldown multiplier
            return upgradeConfig.getDefaultCooldownMultiplier();

        return upgradeConfig.get(spawnerTimeUpgrade).cooldownMultiplier();
    }

    public int getMemberLimit() {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final PlanetMemberLimitUpgradeConfig upgradeConfig = planetConfig.upgrades().memberLimitUpgrades();
        final int memberLimitUpgrade = this.getUpgradeLevel(PlanetUpgrade.MEMBER_LIMIT);

        if (memberLimitUpgrade == PlanetUpgrade.MEMBER_LIMIT.getStartingLevel())
            // If no upgrades have been applied, return the default member size limit
            return upgradeConfig.getDefaultMemberSize();

        return upgradeConfig.get(memberLimitUpgrade).maxMembers();
    }

    public int getBankLimit() {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final int bankLimitUpgrade = this.getUpgradeLevel(PlanetUpgrade.BANK_LIMIT);
        if (bankLimitUpgrade == PlanetUpgrade.BANK_LIMIT.getStartingLevel())
            // If no upgrades have been applied, return the default bank limit
            return planetConfig.upgrades().bankLimitUpgrades().getDefaultBankLimit();

        return planetConfig.upgrades().bankLimitUpgrades().get(bankLimitUpgrade).bankLimit();
    }

    public int getCropsGrowthTickSpeed() {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final PlanetCropsGrowthUpgradeConfig upgradeConfig = planetConfig.upgrades().cropsGrowthUpgrades();
        final int cropsGrowthUpgrade = this.getUpgradeLevel(PlanetUpgrade.CROPS_GROWTH_SPEED);

        if (cropsGrowthUpgrade == PlanetUpgrade.CROPS_GROWTH_SPEED.getStartingLevel())
            // If no upgrades have been applied, return the default tick speed
            return upgradeConfig.getDefaultTickSpeed();

        return upgradeConfig.get(cropsGrowthUpgrade).tickSpeed();
    }

    public float getCropsGrowthMultiplier() {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final PlanetCropsGrowthUpgradeConfig upgradeConfig = planetConfig.upgrades().cropsGrowthUpgrades();
        final int cropsGrowthUpgrade = this.getUpgradeLevel(PlanetUpgrade.CROPS_GROWTH_SPEED);

        if (cropsGrowthUpgrade == PlanetUpgrade.CROPS_GROWTH_SPEED.getStartingLevel())
            // If no upgrades have been applied, return the default growth chance
            return upgradeConfig.getDefaultGrowthMultiplier();

        return upgradeConfig.get(cropsGrowthUpgrade).growthMultiplier();
    }

    public int getFishingMinWaitTicks() {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final int fishingTimeUpgrade = this.getUpgradeLevel(PlanetUpgrade.FISHING_TIME);
        if (fishingTimeUpgrade == PlanetUpgrade.FISHING_TIME.getStartingLevel())
            // If no upgrades have been applied, return the default min wait ticks
            return planetConfig.upgrades().fishingTimeUpgrades().getDefaultMinWaitTicks();

        return planetConfig.upgrades().fishingTimeUpgrades().get(fishingTimeUpgrade).minWaitTicks();
    }

    public int getFishingMaxWaitTicks() {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final int fishingTimeUpgrade = this.getUpgradeLevel(PlanetUpgrade.FISHING_TIME);
        if (fishingTimeUpgrade == PlanetUpgrade.FISHING_TIME.getStartingLevel())
            // If no upgrades have been applied, return the default max wait ticks
            return planetConfig.upgrades().fishingTimeUpgrades().getDefaultMaxWaitTicks();

        return planetConfig.upgrades().fishingTimeUpgrades().get(fishingTimeUpgrade).maxWaitTicks();
    }

    public int getMaxSpawners() {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final int spawnerAmountUpgrade = this.getUpgradeLevel(PlanetUpgrade.SPAWNER_AMOUNT);
        if (spawnerAmountUpgrade == PlanetUpgrade.SPAWNER_AMOUNT.getStartingLevel())
        // If no upgrades have been applied, return the default max spawners
            return planetConfig.upgrades().spawnerAmountUpgrades().getDefaultMaxSpawners();

        return planetConfig.upgrades().spawnerAmountUpgrades().get(spawnerAmountUpgrade).maxSpawners();
    }
}
