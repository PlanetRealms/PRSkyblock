package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingsGUI;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.communication.PlanetDataUpdateNotification;
import com.planetrealms.skyblock.planet.settings.PlanetSettingsGUI;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(PlanetDataUpdateNotification.class)
@NotNullByDefault
public final class PlanetDataUpdateNotificationHandler
        implements NotificationHandler<PlanetDataUpdateNotification> {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    @Override
    public void handle(PlanetDataUpdateNotification event) {
        final String originServer = event.getOriginInstanceId();
        final UUID planetId = event.getPlanetId();

        // The snapshot is authoritative for remote readers, including the lobby.
        remotePlanetManager.add(originServer, event.getPlanetData());

        // Never evict the authoritative planet's own live, mutable data.
        if (!originServer.equals(INSTANCE.getServerId()))
            planetDataManager.removeFromCache(planetId);

        // Refresh only after the new snapshot is installed. A separate player
        // notification may arrive in either order and must not be relied on for cache state.
        taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
            PlanetSettingsGUI.updateGUIsFor(planetId);
            PlanetMemberSettingsGUI.updateGUIsForPlanet(planetId);
        }));
    }
}
