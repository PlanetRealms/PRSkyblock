package gg.mylittleplanet.skyblock.planet.crops.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.crops.task.PlanetCropsGrowthTask;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.crops.PlanetCropsGrowthSpeedUpdateEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlanetCropsUpdateListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onCropGrow(PlanetCropsGrowthSpeedUpdateEvent event) {
        final PlanetData planetData = event.getPlanetData();
        final UUID planetId = planetData.getPlanetId();

        final PlanetInstance planetInstance = planetManager.get(planetId);
        // planet is not loaded, just data is being modified here
        if (planetInstance == null) return;

        // this will cancel the old task and rerun a new one with the updated speed and chances
        planetInstance.getPlanetScheduler().schedule(
                PlanetCropsGrowthTask.TASK_ID,
                new PlanetCropsGrowthTask(INSTANCE, planetInstance)
        );
    }
}
