package com.planetrealms.skyblock.planet.upgrade.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.event.PlanetDataUpdateEvent;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.upgrade.impl.level.PlanetLevelRequirement;
import com.planetrealms.skyblock.planet.upgrade.impl.level.PlanetLevelUpgrade;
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

/** Restores level-upgrade milestone alerts for current region frontier requirements. */
@PRListener
public class PlanetLevelUpgradeListener implements Listener {
    // Only the most recently observed milestone levels need caching. This is a
    // transient notification cache, not the source of truth for GUI progress.
    private final Map<UUID, Map<String, float[]>> progressByPlanet = new HashMap<>();

    @EventHandler
    public void onUpdate(PlanetDataUpdateEvent event) {
        if (!Bukkit.isPrimaryThread()) {
            INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                    this.update(event.getPlanetData())));
            return;
        }
        this.update(event.getPlanetData());
    }

    private void update(PlanetData data) {
        final var config = data.getPlanetConfig().regions();
        final var saved = data.getUnlockedRegions();
        final Map<String, float[]> tracked = progressByPlanet.computeIfAbsent(
                data.getPlanetId(), key -> new HashMap<>());
        tracked.keySet().removeIf(id -> !config.canUnlock(saved, id));
        final var context = new RemotePlanetRequirementContext(RemotePlanetData.of(data));

        for (final var entry : config.regions().entrySet()) {
            final String regionId = entry.getKey();
            if (!config.canUnlock(saved, regionId)) continue;
            final PlanetLevelUpgrade level = entry.getValue().levelUpgrade();
            if (level == null || level.progressRequirements().length == 0) continue;

            final boolean firstObservation = !tracked.containsKey(regionId);
            final float[] previous = tracked.computeIfAbsent(regionId,
                    key -> new float[level.requirements().size()]);
            for (final int index : level.progressRequirements()) {
                final PlanetLevelRequirement requirement = level.requirements().get(index - 1);
                if (requirement.thresholdMessage().isBlank()) continue;
                final float progress = Math.max(0f, Math.min(100f,
                        requirement.requirement().getProgress(context) * 100f));
                float reached = -1;
                for (float threshold : level.progressIntervals()) {
                    if (previous[index - 1] < threshold && progress >= threshold)
                        reached = Math.max(reached, threshold);
                }
                // Do not repeat past thresholds when the server first observes
                // an already-progressed region (e.g. after restart).
                if (!firstObservation && reached >= 0)
                    notifyAllOnlineMembers(data.getMembersUUIDs(true), null,
                            ColorUtils.color(requirement.thresholdMessage(),
                                    Placeholder.parsed("threshold", Integer.toString((int) reached))),
                            INSTANCE.getSounds().get("planet-level-threshold-reached"));
                previous[index - 1] = progress;
            }
        }

        if (tracked.isEmpty()) progressByPlanet.remove(data.getPlanetId());
    }
}
