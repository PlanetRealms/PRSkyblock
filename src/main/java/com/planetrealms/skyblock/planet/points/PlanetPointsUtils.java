package com.planetrealms.skyblock.planet.points;

import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsContext;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.communication.points.PlanetPointsModifyRequest;
import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@UtilityClass
public class PlanetPointsUtils {
    private static final BackendRequestExecutor REQUEST_EXECUTOR = INSTANCE.getBackendRequestExecutor();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();

    public static void addPoints(@NotNull UUID planetId,
                                 @NotNull PlanetPointsSourceType sourceType,
                                 @NotNull PlanetPointsContext context) {
        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final String targetServer = REMOTE_PLANET_MANAGER.getServerByPlanetId(planetId);
            if (targetServer != null) {
                REQUEST_EXECUTOR.forwardBoolean(
                        targetServer,
                        new PlanetPointsModifyRequest(planetId, sourceType, context),
                        DebugSourceImpl.PLANET_POINTS,
                        "point award for planet " + planetId + " from " + sourceType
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
