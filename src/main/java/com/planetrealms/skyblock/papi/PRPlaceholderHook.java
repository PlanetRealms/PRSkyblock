package com.planetrealms.skyblock.papi;

import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.kit.config.KitConfig;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.region.hud.PlanetRegionHudState;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PRPlaceholderHook extends PlaceholderExpansion {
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
        // BetterHud may request PAPI on an async renderer thread.
        // Return only immutable snapshots built by the Bukkit listeners.
        final UUID playerId = player.getUniqueId();
        if (params.equals("region_entry")) return PlanetRegionHudState.entryLine(playerId);
        if (params.startsWith("region_tracking_row_")) {
            final String suffix = params.substring("region_tracking_row_".length());
            final boolean visibility = suffix.endsWith("_visible");
            final String slotString = visibility
                    ? suffix.substring(0, suffix.length() - "_visible".length())
                    : suffix;
            try {
                final int slot = Integer.parseInt(slotString);
                return visibility
                        ? PlanetRegionHudState.trackingRowVisible(playerId, slot)
                        : PlanetRegionHudState.trackingRow(playerId, slot);
            } catch (NumberFormatException ignored) {
                return visibility ? "0" : "";
            }
        }
        if (params.equals("region_tracking_current")) return PlanetRegionHudState.currentTrackedLine(playerId);
        if (params.equals("region_tracking_title")) return PlanetRegionHudState.trackingTitle(playerId);
        if (params.equals("region_tracking_description")) return PlanetRegionHudState.trackingDescription(playerId);
        if (params.equals("region_tracking_amount")) return PlanetRegionHudState.trackingAmount(playerId);
        if (params.equals("region_tracking_percent")) return PlanetRegionHudState.trackingPercent(playerId);
        if (params.equals("region_tracking_progress")) return PlanetRegionHudState.trackingProgress(playerId);
        if (params.equals("region_hud_visible")) return PlanetRegionHudState.hudVisible(playerId);
        if (params.equals("region_tracking_visible")) return PlanetRegionHudState.trackingVisible(playerId);
        if (params.equals("region_entry_visible")) return PlanetRegionHudState.entryVisible(playerId);
        if (params.equals("region_tracking_indicator")) return PlanetRegionHudState.trackingIndicator(playerId);
        if (params.startsWith("region_tracking_")) {
            try {
                return PlanetRegionHudState.trackedLine(
                        playerId, Integer.parseInt(params.substring("region_tracking_".length()))
                );
            } catch (NumberFormatException exception) {
                return "";
            }
        }

        final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
        final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
        final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
        final PRPlayer prPlayer = playerManager.get(playerId, false);
        if (prPlayer == null) return "";
        final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);
        
        if (params.startsWith("kit_on_cooldown_")) {
            final String kitId = params.substring("kit_on_cooldown_".length());
            final KitConfig kitConfig = INSTANCE.getKitConfigManager().get(kitId);
            
            final Long lastUsage = prPlayer.getLastKitUsage().get(kitId);
            return String.valueOf(lastUsage != null && System.currentTimeMillis() - lastUsage < kitConfig.getCooldownMillis());
        }
        if (params.startsWith("kit_cooldown_time_formatted_")) {
            final String kitId = params.substring("kit_cooldown_time_formatted_".length());
            final KitConfig kitConfig = INSTANCE.getKitConfigManager().get(kitId);

            final Long lastUsage = prPlayer.getLastKitUsage().get(kitId);
            if (lastUsage == null) return "0s";
            
            final long remainingMillis = kitConfig.getCooldownMillis() - (System.currentTimeMillis() - lastUsage);
            return TimeUtils.formatTime(remainingMillis / 1000);
        }
        
        return switch (params) {
            case "glow_color" -> {
                final ChatColor color = INSTANCE.getPlayerGlowManager().getCurrentGlowColor(playerId);
                yield color == null ? "&f" : "&" + color.getChar();
            }
            case "glow_color_id" -> prPlayer.getGlowId() == null ? "" : prPlayer.getGlowId();
            case "glow_animation_id" -> prPlayer.getGlowAnimationId() == null ? "" : prPlayer.getGlowAnimationId();
            case "money" -> String.valueOf(prPlayer.getCurrency(PREconomyType.MONEY));
            case "planet_bank" -> {
                final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
                if (planetData == null)
                    yield "0";
                yield String.valueOf(planetData.getBankBalance());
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
