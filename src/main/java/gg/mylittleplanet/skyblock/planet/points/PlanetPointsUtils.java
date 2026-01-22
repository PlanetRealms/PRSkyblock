package gg.mylittleplanet.skyblock.planet.points;

import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsContext;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.points.RemotePlanetPointsModifyEvent;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@UtilityClass
public class PlanetPointsUtils {
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();

    public static void addPoints(@NotNull UUID planetId,
                                 @NotNull PlanetPointsSourceType sourceType,
                                 @NotNull PlanetPointsContext context) {
        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final String targetServer = REMOTE_PLANET_MANAGER.getServerByPlanetId(planetId);
            if (targetServer != null) {
                INSTANCE.getRemoteEventBus().postToServer(
                        new RemotePlanetPointsModifyEvent(planetId, sourceType, context),
                        targetServer
                );
                return;
            }

            final PlanetData planetData = PLANET_DATA_MANAGER.get(planetId, false);
            if (planetData == null) return;

            planetData.addPoints(
                    sourceType,
                    context
            );

            // only save if it's not loaded
            if (!PLANET_DATA_MANAGER.has(planetId))
                PLANET_DATA_MANAGER.saveValue(planetData);
        }));
    }
}
