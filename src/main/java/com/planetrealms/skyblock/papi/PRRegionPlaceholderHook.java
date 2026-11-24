package com.planetrealms.skyblock.papi;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.planet.region.PlanetRegionProgress;
import com.planetrealms.skyblock.planet.region.PlanetRegionUnlockRequirements;
import com.planetrealms.skyblock.planet.region.PlanetRegionsConfig;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * PlaceholderAPI expansion for planet regions (%prregion_<param>%).
 */
@NotNullByDefault
public class PRRegionPlaceholderHook extends PlaceholderExpansion {

    private static final Cache<UUID, PlanetSnapshot> CACHE = CacheBuilder.newBuilder()
            .expireAfterWrite(3, TimeUnit.SECONDS)
            .maximumSize(1000)
            .build();

    public record RegionSnapshot(
            String state,
            String name,
            String progress,
            String main,
            String daily,
            String weekly
    ) {}

    public record PlanetSnapshot(
            int unlockPoints,
            Map<String, RegionSnapshot> regions
    ) {}

    @Override
    public String getIdentifier() {
        return "prregion";
    }

    @Override
    public String getAuthor() {
        return "Wega";
    }

    @Override
    public String getVersion() {
        return "1.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onRequest(@Nullable OfflinePlayer player, String params) {
        if (player == null || params.isEmpty()) return "";

        if (params.equals("current")) 
            return getCurrentRegionId(player);
        
        if (params.equals("current_name")) 
            return getCurrentRegionDisplayName(player);

        final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
        final UUID planetId = playerManager.getPlanetIdForPlayer(player.getUniqueId());

        final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
        final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
        if (planetData == null) 
            return handleNoPlanet(params);

        if (params.equals("unlock_points")) 
            return String.valueOf(planetData.getRegionUnlockPoints());

        final PlanetSnapshot snapshot = getOrComputeSnapshot(planetId, planetData);

        if (params.startsWith("state_")) {
            final String regionId = params.substring("state_".length());
            final RegionSnapshot region = snapshot.regions().get(regionId);
            return region != null ? region.state() : "locked";
        }
        
        if (params.startsWith("name_")) {
            final String regionId = params.substring("name_".length());
            final RegionSnapshot region = snapshot.regions().get(regionId);
            return region != null ? region.name() : "";
        }
        
        if (params.startsWith("progress_")) {
            final String regionId = params.substring("progress_".length());
            final RegionSnapshot region = snapshot.regions().get(regionId);
            return region != null ? region.progress() : "0";
        }
        
        if (params.startsWith("main_")) {
            final String regionId = params.substring("main_".length());
            final RegionSnapshot region = snapshot.regions().get(regionId);
            return region != null ? region.main() : "null";
        }
        
        if (params.startsWith("daily_")) {
            final String regionId = params.substring("daily_".length());
            final RegionSnapshot region = snapshot.regions().get(regionId);
            return region != null ? region.daily() : "null";
        }
        
        if (params.startsWith("weekly_")) {
            final String regionId = params.substring("weekly_".length());
            final RegionSnapshot region = snapshot.regions().get(regionId);
            return region != null ? region.weekly() : "null";
        }

        return null;
    }

    private static @Nullable String handleNoPlanet(String params) {
        if (params.equals("unlock_points")) return "0";
        if (params.startsWith("state_")) return "locked";
        if (params.startsWith("progress_")) return "0";
        if (params.startsWith("name_")) return "";
        if (params.startsWith("main_") || params.startsWith("daily_") || params.startsWith("weekly_"))
            return "null";
        return null;
    }

    private static String getCurrentRegionId(OfflinePlayer player) {
        final Player online = player.getPlayer();
        if (online == null) return "null";

        final PlanetInstance instance = INSTANCE.getPlanetManager().getInstanceFromWorld(online.getWorld().getName());
        if (instance == null) return "null";

        final PlanetRegionsConfig config = instance.getPlanetData().getPlanetConfig().regionsConfig();
        final PlanetRegionConfig region = config.regionAt(online.getLocation().getBlockX(), online.getLocation().getBlockZ());
        return region != null ? region.id() : "null";
    }

    private static String getCurrentRegionDisplayName(OfflinePlayer player) {
        final Player online = player.getPlayer();
        if (online == null) return "null";

        final PlanetInstance instance = INSTANCE.getPlanetManager().getInstanceFromWorld(online.getWorld().getName());
        if (instance == null) return "null";

        final PlanetRegionsConfig config = instance.getPlanetData().getPlanetConfig().regionsConfig();
        final PlanetRegionConfig region = config.regionAt(online.getLocation().getBlockX(), online.getLocation().getBlockZ());
        return region != null ? MiniMessage.miniMessage().serialize(region.displayName()) : "null";
    }

    private static PlanetSnapshot getOrComputeSnapshot(UUID planetId, RemotePlanetData data) {
        final PlanetSnapshot existing = CACHE.getIfPresent(planetId);
        if (existing != null) {
            return existing;
        }

        final PlanetRegionsConfig config = data.getPlanetConfig().regionsConfig();
        final Set<String> unlocked = data.getUnlockedRegions();
        final RemotePlanetRequirementContext context = new RemotePlanetRequirementContext(data);
        final Map<String, RegionSnapshot> regionSnapshots = new HashMap<>();

        for (final Map.Entry<String, PlanetRegionConfig> entry : config.getRegions().entrySet()) {
            final String id = entry.getKey();
            final PlanetRegionConfig region = entry.getValue();

            final boolean isUnlocked = unlocked.contains(id);
            final boolean canUnlock = !isUnlocked && config.canUnlock(unlocked, id);

            final String state;

            if (isUnlocked) {
                state = PlanetRegionProgress.completionStatus(region, data).name();
            } else if (canUnlock) {
                state = PlanetRegionUnlockRequirements.areMet(region, data)
                        ? "available"
                        : "unmet";
            } else {
                state = "locked";
            }

            final String name = MiniMessage.miniMessage().serialize(region.displayName());

            final float progress = isUnlocked ? PlanetRegionProgress.totalProgress(region, data) : 0f;
            final String progressStr = String.valueOf(Math.round(Math.clamp(progress, 0f, 1f) * 100f));

            final String main = formatRequirementProgress(region.id(), region.requirements(), PlanetRegionProgress.Period.ONCE, data, context);
            final String daily = formatRequirementProgress(region.id(), region.dailyChallenges(), PlanetRegionProgress.Period.DAILY, data, context);
            final String weekly = formatRequirementProgress(region.id(), region.weeklyChallenges(), PlanetRegionProgress.Period.WEEKLY, data, context);

            regionSnapshots.put(id, new RegionSnapshot(state, name, progressStr, main, daily, weekly));
        }

        final PlanetSnapshot snapshot = new PlanetSnapshot(data.getRegionUnlockPoints(), Map.copyOf(regionSnapshots));
        CACHE.put(planetId, snapshot);
        return snapshot;
    }

    private static String formatRequirementProgress(
            String regionId,
            List<?> requirements,
            PlanetRegionProgress.Period period,
            RemotePlanetData data,
            RemotePlanetRequirementContext context
    ) {
        if (requirements.isEmpty()) return "null";

        int done = 0;
        final int total = requirements.size();
        for (int i = 0; i < total; i++) {
            final PlanetRegionProgress.Entry entry = new PlanetRegionProgress.Entry((com.planetrealms.skyblock.planet.region.PlanetRegionRequirement) requirements.get(i), period, i);
            if (PlanetRegionProgress.isMet(regionId, entry, data, context)) {
                done++;
            }
        }
        
        return done + "/" + total;
    }
}
