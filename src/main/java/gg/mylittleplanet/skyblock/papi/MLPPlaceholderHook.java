package gg.mylittleplanet.skyblock.papi;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.UUID;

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

        return switch (params) {
            case "stars" -> String.valueOf(mlpPlayer.getCurrency(MLPEconomyType.STARS));
            case "stars_formatted" -> numberFormat.format(mlpPlayer.getCurrency(MLPEconomyType.STARS));
            case "money" -> String.valueOf(mlpPlayer.getCurrency(MLPEconomyType.MONEY));
            case "money_formatted" -> numberFormat.format(mlpPlayer.getCurrency(MLPEconomyType.MONEY));
            case "exp" -> String.valueOf(mlpPlayer.getCurrency(MLPEconomyType.EXP));
            case "exp_formatted" -> numberFormat.format(mlpPlayer.getCurrency(MLPEconomyType.EXP));
            case "planet_level" -> {
                // FIXME this means I need to have the planet loaded at all times on at least one server!!
                final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, true);
                if (planetData == null)
                    yield "1";
                final int currentLevel = planetData.getSizeUpgrade();
                yield String.valueOf(currentLevel + 1);
            }
            case "planet_next_level" -> {
                final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, true);
                if (planetData == null)
                    yield "2";
                final int currentLevel = planetData.getSizeUpgrade();
                yield String.valueOf(currentLevel + 2);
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
