package com.planetrealms.skyblock.planet.region.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.actions.context.RemotePlanetActionContext;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.event.PlanetDataUpdateEvent;
import com.planetrealms.skyblock.planet.event.PlanetShutdownEvent;
import com.planetrealms.skyblock.planet.region.PlanetRegionProgress;
import com.planetrealms.skyblock.planet.region.PlanetRegionRequirement;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

/**
 * Observes requirement milestones for owned regions. State is transient and
 * seeded on the first observation to avoid replaying old progress on restart.
 */
@PRListener
public class PlanetRegionUnlockProgressListener implements Listener {

    private final Map<UUID, Map<String, Map<String, Float>>> progressByPlanet = new HashMap<>();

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
        progressByPlanet.remove(event.getPlanetInstance().getPlanetId());
    }

    private void update(PlanetData data) {
        // Observe progress before awarding: refreshRegionProgress() itself posts
        // another data update, so refreshing first could consume the crossing.
        final RemotePlanetData before = RemotePlanetData.of(data);
        final UUID planetId = data.getPlanetId();
        final var config = data.getPlanetConfig().regionsConfig();
        final Map<String, Map<String, Float>> tracked =
                progressByPlanet.computeIfAbsent(planetId, _ -> new HashMap<>());
        final Set<String> active = new HashSet<>(data.getUnlockedRegions());
        tracked.keySet().removeIf(id -> !active.contains(id));

        final RemotePlanetRequirementContext context = new RemotePlanetRequirementContext(before);
        for (final String regionId : active) {
            final var region = config.getRegions().get(regionId);
            if (region == null) continue;
            final var entries = PlanetRegionProgress.entries(region);
            if (entries.isEmpty()) continue;

            final Map<String, Float> previous = tracked.computeIfAbsent(regionId, _ -> new HashMap<>());
            final boolean newlyRewarded = !before.getRewardedRegions().contains(regionId)
                    && PlanetRegionProgress.isComplete(region, before);
            for (final int index : region.progressRequirements()) {
                final var entry = entries.get(index - 1);
                final PlanetRegionRequirement requirement = entry.requirement();
                if (requirement.thresholdMessage().isBlank() && requirement.progressActions().isEmpty())
                    continue;

                final String key = PlanetRegionProgress.challengeKey(regionId, entry)
                        + ":" + PlanetRegionProgress.currentPeriod(entry.period());
                final float progress = newlyRewarded
                        ? 100f
                        : Math.clamp(PlanetRegionProgress.progress(regionId, entry, before, context) * 100f, 0f, 100f);
                final Float cachedProgress = previous.put(key, progress);
                // A newly completed region deserves its 100% announcement even
                // when the first stat event already completes a tiny objective.
                // Older incomplete regions still seed their baseline silently.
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

                final Map<String, String> placeholders = Map.of(
                        "<threshold>",
                        Float.toString(reached).replaceAll("\\.0$", ""),
                        "<region_id>",
                        regionId,
                        "<requirement_index>",
                        Integer.toString(index),
                        "<progress>",
                        Float.toString(progress).replaceAll("\\.0$", "")
                );
                if (!requirement.progressActions().isEmpty()) {
                    for (final UUID memberId : data.getMembersUUIDs(true)) {
                        final var member = Bukkit.getPlayer(memberId);
                        if (member == null || !member.isOnline()) continue;
                        final var prPlayer = INSTANCE.getPlayerManager().getFromCache(memberId);
                        if (prPlayer == null) continue;
                        INSTANCE.getCustomActionManager().runActionAsync(
                                new RemotePlanetActionContext(prPlayer, before),
                                requirement.progressActions(),
                                new HashMap<>(placeholders),
                                false
                        );
                    }
                } else if (!requirement.thresholdMessage().isBlank()) {
                    notifyAllOnlineMembers(
                            data.getMembersUUIDs(true),
                            null,
                            ColorUtils.color(
                                    requirement.thresholdMessage(),
                                    Placeholder.parsed("threshold", placeholders.get("<threshold>")),
                                    Placeholder.component("region", region.displayName())
                            ),
                            INSTANCE.getSounds().get("planet-level-threshold-reached")
                    );
                }
            }
            // Remove obsolete period entries; a daily reset should establish a
            // fresh baseline rather than compare against yesterday's 100%.
            final Set<String> keys = new HashSet<>();
            for (final int index : region.progressRequirements()) {
                final var entry = entries.get(index - 1);
                keys.add(
                        PlanetRegionProgress.challengeKey(regionId, entry)
                                + ":" + PlanetRegionProgress.currentPeriod(entry.period())
                );
            }
            previous.keySet().retainAll(keys);
        }

        if (tracked.isEmpty()) progressByPlanet.remove(planetId);
        // Awards/synchronization run only after milestone comparisons are saved.
        data.refreshRegionProgress();
    }
}
