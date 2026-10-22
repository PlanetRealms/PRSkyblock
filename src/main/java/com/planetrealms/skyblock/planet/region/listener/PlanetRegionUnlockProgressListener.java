package com.planetrealms.skyblock.planet.region.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.event.PlanetDataUpdateEvent;
import com.planetrealms.skyblock.planet.event.PlanetShutdownEvent;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.planet.region.PlanetRegionRequirement;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

/**
 * Restores level-upgrade milestone alerts for current region frontier requirements.
 */
@PRListener
public class PlanetRegionUnlockProgressListener implements Listener {
    // Only the most recently observed milestone levels need caching. This is a
    // transient notification cache, not the source of truth for GUI progress.
    private final Map<UUID, Map<String, float[]>> progressByPlanet = new HashMap<>();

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
        final var config = data.getPlanetConfig().regionsConfig();
        final var saved = data.getUnlockedRegions();

        final Map<String, float[]> tracked = progressByPlanet.computeIfAbsent(data.getPlanetId(), _ -> new HashMap<>());

        tracked.keySet().removeIf(id -> !config.canUnlock(saved, id));
        final var context = new RemotePlanetRequirementContext(RemotePlanetData.of(data));

        for (final var entry : config.getRegions().entrySet()) {
            final String regionId = entry.getKey();
            if (!config.canUnlock(saved, regionId)) continue;

            final PlanetRegionConfig region = entry.getValue();
            if (region.progressRequirements().length == 0) continue;

            final boolean firstObservation = !tracked.containsKey(regionId);
            final float[] previous = tracked.computeIfAbsent(regionId, _ -> new float[region.requirements().size()]);

            for (final int index : region.progressRequirements()) {
                final PlanetRegionRequirement requirement = region.requirements().get(index - 1);
                if (requirement.thresholdMessage().isBlank()) continue;

                final float progress = Math.clamp(requirement.requirement().getProgress(context) * 100f, 0f, 100f);
                float reached = -1;

                for (float threshold : region.progressIntervals()) {
                    if (previous[index - 1] < threshold && progress >= threshold)
                        reached = Math.max(reached, threshold);
                }
                // Do not repeat past thresholds when the server first observes
                // an already-progressed region (e.g. after restart).
                if (!firstObservation && reached >= 0)
                    notifyAllOnlineMembers(
                            data.getMembersUUIDs(true),
                            null,
                            ColorUtils.color(
                                    requirement.thresholdMessage(),
                                    Placeholder.parsed("threshold", Integer.toString((int) reached))
                            ),
                            INSTANCE.getSounds().get("planet-level-threshold-reached")
                    );
                previous[index - 1] = progress;
            }
        }

        if (tracked.isEmpty())
            progressByPlanet.remove(data.getPlanetId());
    }
}
