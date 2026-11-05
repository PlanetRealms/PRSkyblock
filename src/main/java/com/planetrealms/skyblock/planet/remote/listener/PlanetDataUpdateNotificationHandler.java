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

        final var previous = remotePlanetManager.getPlanetDataByPlanetId(originServer, planetId);
        final var updated = event.getPlanetData();
        final boolean settingsChanged = previous == null
                || !previous.getSettings().equals(updated.getSettings());
        final boolean memberSettingsChanged = previous == null
                || !previous.getMembers().equals(updated.getMembers());

        // The snapshot is authoritative for remote readers, including the lobby.
        remotePlanetManager.add(originServer, updated);

        // Never evict the authoritative planet's own live, mutable data.
        if (!originServer.equals(INSTANCE.getServerId()))
            planetDataManager.removeFromCache(planetId);

        // Refresh after the new snapshot is installed, not after the separate
        // player notification, which may arrive earlier or later.
        // Other planet updates (points, boosters, visitors, etc.) should not
        // repeatedly rebuild setting GUIs.
        if (settingsChanged || memberSettingsChanged) {
            taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
                if (settingsChanged)
                    PlanetSettingsGUI.updateGUIsFor(planetId);
                if (memberSettingsChanged)
                    PlanetMemberSettingsGUI.updateGUIsForPlanet(planetId);
            }));
        }
    }
}
