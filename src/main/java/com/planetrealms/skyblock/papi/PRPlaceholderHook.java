package com.planetrealms.skyblock.papi;

import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import me.clip.placeholderapi.PlaceholderAPI;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.text.NumberFormat;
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

        // TAB owns scoreboard teams, so it needs the current animated color as
        // the last color in tagprefix instead of GlowingEntities assigning a team.
        if (params.equals("glow_color")) {
            final ChatColor color = INSTANCE.getPlayerGlowManager().getCurrentGlowColor(playerId);
            return color == null ? "&f" : "&" + color.getChar();
        }

        final PRPlayer prPlayer = playerManager.get(playerId, false);
        if (prPlayer == null) return "";
        final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);

        // Handle universal placeholder output transformations (%pr_transform_<placeholder>%)
        // FIXME maybe create a new hook for this?
        if (params.startsWith("transform_")) {
            String innerPlaceholder = params.substring(10);
            // Prevent infinite recursive transform calls
            if (innerPlaceholder.startsWith("transform_")) return null;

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

        return switch (params) {
            case "money" -> String.valueOf(prPlayer.getCurrency(PREconomyType.MONEY));
            case "money_formatted" -> numberFormat.format(prPlayer.getCurrency(PREconomyType.MONEY));
            case "planet_bank" -> {
                final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
                if (planetData == null)
                    yield "0";
                yield String.valueOf(planetData.getBankBalance());
            }
            // FIXME we can probs create the formatted variant universally
            case "planet_bank_formatted" -> {
                final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
                if (planetData == null)
                    yield "0";
                yield numberFormat.format(planetData.getBankBalance());
            }
            case "planet_level" -> {
                final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
                if (planetData == null)
                    yield "1";
                final int currentLevel = planetData.getUnlockedRegions().size();
                yield String.valueOf(currentLevel);
            }
            case "planet_next_level" -> {
                final RemotePlanetData data = remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
                if (data == null) yield "2";

                final var regions = data.getPlanetConfig().regionsConfig();
                final boolean available = regions.getRegions().keySet().stream()
                        .anyMatch(id -> regions.canUnlock(data.getUnlockedRegions(), id));
                yield available
                        ? String.valueOf(data.getUnlockedRegions().size() + 1)
                        : "MAX";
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
