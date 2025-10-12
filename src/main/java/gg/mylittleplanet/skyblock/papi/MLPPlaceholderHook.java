package gg.mylittleplanet.skyblock.papi;

import gg.mylittleplanet.commons.utils.NumberUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.size.PlanetSizeUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.size.PlanetSizeUpgradeConfig;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.requirement.Requirement;
import gg.mylittleplanet.skyblock.requirement.RequirementUtils;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirementContext;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

// FIXME does not update progress cross server
public class MLPPlaceholderHook extends PlaceholderExpansion {
    private final NumberFormat numberFormat;

    public MLPPlaceholderHook() {
        this.numberFormat = NumberFormat.getCompactNumberInstance(Locale.US, NumberFormat.Style.SHORT);
        this.numberFormat.setMaximumFractionDigits(3);
        this.numberFormat.setMinimumFractionDigits(1);
    }

    @Override
    public @NotNull String getIdentifier() {
        return "mlp";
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
        final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();
        final RemotePlanetManager remotePlanetManager = MLPSkyblock.INSTANCE.getRemotePlanetManager();
        final UUID playerId = player.getUniqueId();
        final MLPPlayer mlpPlayer = playerManager.get(playerId, false);
        if (mlpPlayer == null) return "";
        final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);

        if (params.startsWith("planet_next_level_progress_percentage_")) {
            final String decimals = params.replace("planet_next_level_progress_percentage_", "");
            int decimalPlaces = Integer.parseInt(decimals);
            if (decimalPlaces < 0) decimalPlaces = 0;

            final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
            if (planetData == null)
                return "0";

            final int currentLevel = planetData.getUpgrades().getUpgradeLevel(PlanetUpgrade.SIZE);
            final int nextLevel = currentLevel + 1;
            final PlanetSizeUpgradeConfig sizeUpgrades = planetData.getPlanetConfig().upgrades().sizeUpgrades();
            if (nextLevel > sizeUpgrades.getMaxUpgrade())
                return "1";

            final PlanetSizeUpgrade sizeUpgrade = sizeUpgrades.get(nextLevel);
            final int[] progressRequirements = sizeUpgrade.progressRequirements();
            if (progressRequirements.length == 0)
                return "1";

            final List<Requirement> requirements = new ArrayList<>();
            for (int reqIndex : progressRequirements) {
                final Requirement req = sizeUpgrade.requirements().get(reqIndex - 1);
                requirements.add(req);
            }

            final RemotePlanetRequirementContext context = new RemotePlanetRequirementContext(
                    mlpPlayer, planetData
            );
            final float progress = RequirementUtils.getRequirementsProgress(requirements, context);
            System.out.println("PROGRESS = " + progress);
            final float num = NumberUtils.roundBy(progress * 100, decimalPlaces);
            if (decimalPlaces < 1)
                return String.valueOf((int) num);

            return String.valueOf(num);
        }

        return switch (params) {
            case "stars" -> String.valueOf(mlpPlayer.getCurrency(MLPEconomyType.STARS));
            case "stars_formatted" -> numberFormat.format(mlpPlayer.getCurrency(MLPEconomyType.STARS));
            case "money" -> String.valueOf(mlpPlayer.getCurrency(MLPEconomyType.MONEY));
            case "money_formatted" -> numberFormat.format(mlpPlayer.getCurrency(MLPEconomyType.MONEY));
            case "exp" -> String.valueOf(mlpPlayer.getCurrency(MLPEconomyType.EXP));
            case "exp_formatted" -> numberFormat.format(mlpPlayer.getCurrency(MLPEconomyType.EXP));
            case "planet_level" -> {
                final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
                if (planetData == null)
                    yield "1";
                final int currentLevel = planetData.getUpgrades().getUpgradeLevel(PlanetUpgrade.SIZE);
                yield String.valueOf(currentLevel + 1);
            }
            case "planet_next_level" -> {
                final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
                if (planetData == null)
                    yield "2";
                final int currentLevel = planetData.getUpgrades().getUpgradeLevel(PlanetUpgrade.SIZE);
                final int nextLevel = currentLevel + 1;
                if (nextLevel > planetData.getPlanetConfig().upgrades().sizeUpgrades().getMaxUpgrade())
                    yield "MAX";
                yield String.valueOf(currentLevel + 2);
            }
            case "planet_next_level_progress" -> {
                final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
                if (planetData == null)
                    yield "0";

                final int currentLevel = planetData.getUpgrades().getUpgradeLevel(PlanetUpgrade.SIZE);
                final int nextLevel = currentLevel + 1;
                final PlanetSizeUpgradeConfig sizeUpgrades = planetData.getPlanetConfig().upgrades().sizeUpgrades();
                if (nextLevel > sizeUpgrades.getMaxUpgrade())
                    yield "1";

                final PlanetSizeUpgrade sizeUpgrade = sizeUpgrades.get(nextLevel);
                final int[] progressRequirements = sizeUpgrade.progressRequirements();
                if (progressRequirements.length == 0)
                    yield "1";

                final List<Requirement> requirements = new ArrayList<>();
                for (int reqIndex : progressRequirements) {
                    final Requirement req = sizeUpgrade.requirements().get(reqIndex - 1);
                    requirements.add(req);
                }

                final RemotePlanetRequirementContext context = new RemotePlanetRequirementContext(
                        mlpPlayer, planetData
                );
                yield String.valueOf(RequirementUtils.getRequirementsProgress(requirements, context));
            }
            case "spawned_pet" -> {
                if (mlpPlayer.getSpawnedPet() == null)
                    yield "null";
                yield mlpPlayer.getSpawnedPet().getPlayerPet().getDisplayName();
            }
            default -> null;
        };
    }
}
