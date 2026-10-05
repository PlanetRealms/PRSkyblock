package com.planetrealms.skyblock.papi;

import com.planetrealms.commons.utils.NumberUtils;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgrade;
import com.planetrealms.skyblock.planet.upgrade.impl.level.PlanetLevelUpgrade;
import com.planetrealms.skyblock.planet.upgrade.impl.level.PlanetLevelUpgradeConfig;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.requirement.Requirement;
import com.planetrealms.skyblock.requirement.RequirementUtils;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import me.clip.placeholderapi.PlaceholderAPI;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PRPlaceholderHook extends PlaceholderExpansion {
    private final NumberFormat numberFormat;

    public PRPlaceholderHook() {
        this.numberFormat = NumberFormat.getCompactNumberInstance(Locale.US, NumberFormat.Style.SHORT);
        this.numberFormat.setMaximumFractionDigits(3);
        this.numberFormat.setMinimumFractionDigits(1);
    }

    @Override
    public @NotNull String getIdentifier() {
        return "pr";
    }

    @Override
    public @NotNull String getAuthor() {
        return "Wega";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onRequest(OfflinePlayer player, @NotNull String params) {
        final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
        final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
        final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
        final UUID playerId = player.getUniqueId();
        final PRPlayer prPlayer = playerManager.get(playerId, false);
        if (prPlayer == null) return "";
        final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);

        // Handle universal placeholder output transformations (%pr_transform_<placeholder>%)
        if (params.startsWith("transform_")) {
            String innerPlaceholder = params.substring(10);

            // Prevent infinite recursive transform calls
            if (innerPlaceholder.startsWith("transform_")) {
                return null;
            }

            // Trim optional ; delimiters if specified
            if (innerPlaceholder.startsWith(";") && innerPlaceholder.endsWith(";") && innerPlaceholder.length() > 1) {
                innerPlaceholder = innerPlaceholder.substring(1, innerPlaceholder.length() - 1);
            }

            final String rawPlaceholder;
            final String configKey;

            if (innerPlaceholder.startsWith("pr_")) {
                rawPlaceholder = "%" + innerPlaceholder + "%";
                configKey = innerPlaceholder.substring(3);
            } else {
                // Try direct pr expansion first if applicable
                final String prAttempt = onRequest(player, innerPlaceholder);
                if (prAttempt != null) {
                    final String transformation = PlaceholderTransformationsConfig.getTransformation(innerPlaceholder, prAttempt);
                    return transformation != null ? transformation : prAttempt;
                }
                rawPlaceholder = "%" + innerPlaceholder + "%";
                configKey = innerPlaceholder;
            }

            // Evaluate placeholder value and look up transformation
            final String evaluated = PlaceholderAPI.setPlaceholders(player, rawPlaceholder);
            final String transformation = PlaceholderTransformationsConfig.getTransformation(configKey, evaluated);

            return transformation != null ? transformation : evaluated;
        }

        if (params.startsWith("planet_next_level_progress_percentage_")) {
            final String decimals = params.replace("planet_next_level_progress_percentage_", "");
            int decimalPlaces = Integer.parseInt(decimals);
            if (decimalPlaces < 0) decimalPlaces = 0;

            final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
            if (planetData == null)
                return "0";

            final int currentLevel = planetData.getUpgrades().getUpgradeLevel(PlanetUpgrade.LEVEL);
            final int nextLevel = currentLevel + 1;
            final PlanetLevelUpgradeConfig levelUpgrades = planetData.getPlanetConfig().upgrades().levelUpgrades();
            if (nextLevel > levelUpgrades.getMaxUpgrade())
                return "100";

            final PlanetLevelUpgrade levelUpgrade = levelUpgrades.get(nextLevel);
            final int[] progressRequirements = levelUpgrade.progressRequirements();
            if (progressRequirements.length == 0)
                return "100";

            final List<Requirement> requirements = new ArrayList<>();
            for (int reqIndex : progressRequirements) {
                final Requirement req = levelUpgrade.requirements().get(reqIndex - 1).requirement();
                requirements.add(req);
            }

            final RemotePlanetRequirementContext context = new RemotePlanetRequirementContext(
                    planetData
            );
            final float progress = RequirementUtils.getRequirementsProgress(requirements, context);
            final float num = NumberUtils.roundBy(progress * 100, decimalPlaces);
            if (decimalPlaces < 1)
                return String.valueOf((int) num);

            return String.valueOf(num);
        }

        return switch (params) {
            case "stars" -> String.valueOf(prPlayer.getCurrency(PREconomyType.STARS));
            case "stars_formatted" -> numberFormat.format(prPlayer.getCurrency(PREconomyType.STARS));
            case "money" -> String.valueOf(prPlayer.getCurrency(PREconomyType.MONEY));
            case "money_formatted" -> numberFormat.format(prPlayer.getCurrency(PREconomyType.MONEY));
            case "planet_level" -> {
                final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
                if (planetData == null)
                    yield PlanetUpgrade.LEVEL.getStartingLevel() + "";
                final int currentLevel = planetData.getUpgrades().getUpgradeLevel(PlanetUpgrade.LEVEL);
                yield String.valueOf(currentLevel);
            }
            case "planet_next_level" -> {
                final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
                if (planetData == null)
                    yield PlanetUpgrade.LEVEL.getStartingLevel() + 1 + "";
                final int currentLevel = planetData.getUpgrades().getUpgradeLevel(PlanetUpgrade.LEVEL);
                final int nextLevel = currentLevel + 1;
                if (nextLevel > planetData.getPlanetConfig().upgrades().levelUpgrades().getMaxUpgrade())
                    yield "MAX";
                yield String.valueOf(nextLevel);
            }
            case "planet_next_level_progress" -> {
                final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
                if (planetData == null)
                    yield "0";

                final int currentLevel = planetData.getUpgrades().getUpgradeLevel(PlanetUpgrade.LEVEL);
                final int nextLevel = currentLevel + 1;
                final PlanetLevelUpgradeConfig levelUpgrades = planetData.getPlanetConfig().upgrades().levelUpgrades();
                if (nextLevel > levelUpgrades.getMaxUpgrade())
                    yield "1";

                final PlanetLevelUpgrade levelUpgrade = levelUpgrades.get(nextLevel);
                final int[] progressRequirements = levelUpgrade.progressRequirements();
                if (progressRequirements.length == 0)
                    yield "1";

                final List<Requirement> requirements = new ArrayList<>();
                for (int reqIndex : progressRequirements) {
                    final Requirement req = levelUpgrade.requirements().get(reqIndex - 1).requirement();
                    requirements.add(req);
                }

                final RemotePlanetRequirementContext context = new RemotePlanetRequirementContext(
                        planetData
                );
                yield String.valueOf(RequirementUtils.getRequirementsProgress(requirements, context));
            }
            case "spawned_pet" -> {
                if (prPlayer.getSpawnedPet() == null)
                    yield "null";
                yield prPlayer.getSpawnedPet().getPlayerPet().getDisplayName();
            }
            case "planet_tag" -> {
                final var planetTag = planetDataManager.getPlanetTagByPlanetId(planetId);
                if (planetTag == null)
                    yield "";
                yield planetTag;
            }
            default -> null;
        };
    }
}
