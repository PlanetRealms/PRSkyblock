package com.planetrealms.skyblock.planet.region.listener;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.actions.context.RemotePlanetActionContext;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.event.PlanetDataUpdateEvent;
import com.planetrealms.skyblock.planet.event.PlanetShutdownEvent;
import com.planetrealms.skyblock.planet.region.PlanetRegionProgress;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Observes requirement milestones for owned regions. State is transient and
 * seeded on the first observation to avoid replaying old progress on restart.
 */
@PRListener
@NotNullByDefault
public class PlanetRegionUnlockProgressListener implements Listener {

    private final Map<UUID, Map<String, Float>> progressByPlanet = new HashMap<>();

    private static String formatPercent(float value) {
        return value == (int) value ? Integer.toString((int) value) : Float.toString(value);
    }

    @EventHandler
    public void onUpdate(PlanetDataUpdateEvent event) {
        if (!Bukkit.isPrimaryThread()) {
            INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ ->
                    this.update(event.getPlanetData())
            ));
            return;
        }
        this.update(event.getPlanetData());
    }

    @EventHandler
    public void onShutdown(PlanetShutdownEvent event) {
        this.progressByPlanet.remove(event.getPlanetInstance().getPlanetId());
    }

    private void update(PlanetData data) {
        // Observe progress before awarding: refreshRegionProgress() itself posts
        // another data update, so refreshing first could consume the crossing.
        final RemotePlanetData before = RemotePlanetData.of(data);
        final UUID planetId = data.getPlanetId();
        final var config = data.getPlanetConfig().regionsConfig();
        final Map<String, Float> tracked = this.progressByPlanet.computeIfAbsent(planetId, _ -> new HashMap<>());
        final Set<String> activeKeys = new HashSet<>();

        final RemotePlanetRequirementContext context = new RemotePlanetRequirementContext(before);
        for (final String regionId : before.getUnlockedRegions()) {
            final var region = config.getRegions().get(regionId);
            if (region == null) continue;
            final var entries = PlanetRegionProgress.entries(region);
            if (entries.isEmpty()) continue;

            final boolean newlyRewarded = !before.getRewardedRegions().contains(regionId)
                    && PlanetRegionProgress.isComplete(region, before);
            for (int index = 0; index < entries.size(); index++) {
                final var entry = entries.get(index);
                final var actions = entry.requirement().progressActions();
                if (actions.isEmpty()) continue;

                final String key = PlanetRegionProgress.challengeKey(regionId, entry)
                        + ":" + PlanetRegionProgress.currentPeriod(entry.period());
                activeKeys.add(key);
                final float progress = newlyRewarded
                        ? 100f
                        : Math.clamp(PlanetRegionProgress.progress(regionId, entry, before, context) * 100f, 0f, 100f);
                final @Nullable Float cachedProgress = tracked.put(key, progress);
                // A newly completed region deserves its 100% announcement even
                // when the first stat event already completes a tiny objective.
                // Incomplete regions seed their baseline on first observation.
                final float oldProgress = cachedProgress != null
                        ? cachedProgress
                        : newlyRewarded ? 0f : progress;
                if (progress <= oldProgress) continue;

                // Use the highest crossed milestone per update to avoid four
                // announcements when a small target completes in one action.
                float reached = -1f;
                for (final float threshold : region.progressIntervals())
                    if (oldProgress < threshold && progress >= threshold)
                        reached = Math.max(reached, threshold);
                if (reached < 0f) continue;

                final String plainRegion = PlainTextComponentSerializer.plainText().serialize(region.displayName());
                final String period = switch (entry.period()) {
                    case ONCE -> "Main";
                    case DAILY -> "Daily";
                    case WEEKLY -> "Weekly";
                };
                final Map<String, String> placeholders = Map.of(
                        "<threshold>",
                        formatPercent(reached),
                        "<region_id>",
                        regionId,
                        "<region>",
                        plainRegion,
                        "<period>",
                        period,
                        "<requirement_index>",
                        Integer.toString(index + 1),
                        "<progress>",
                        formatPercent(progress)
                );
                for (final UUID memberId : data.getMembersUUIDs(true)) {
                    final var member = Bukkit.getPlayer(memberId);
                    if (member == null || !member.isOnline()) continue;
                    final var prPlayer = INSTANCE.getPlayerManager().getFromCache(memberId);
                    if (prPlayer == null) continue;
                    INSTANCE.getCustomActionManager().runActionAsync(
                            new RemotePlanetActionContext(prPlayer, before),
                            actions,
                            new HashMap<>(placeholders),
                            false
                    );
                }
            }
        }

        // Each new daily or weekly period starts with a fresh observation.
        tracked.keySet().retainAll(activeKeys);
        if (tracked.isEmpty()) this.progressByPlanet.remove(planetId);
        // Awards/synchronization run only after milestone comparisons are saved.
        data.refreshRegionProgress();
    }
}
