package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.settings.PlanetSettingsGUI;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingsGUI;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.communication.PlanetDataUpdateNotification;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(PlanetDataUpdateNotification.class)
public class PlanetDataUpdateNotificationHandler implements NotificationHandler<PlanetDataUpdateNotification> {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public void handle(@NotNull PlanetDataUpdateNotification event) {
        final String instanceId = event.getOriginInstanceId();
        final UUID planetId = event.getPlanetId();

        final RemotePlanetData data = event.getPlanetData();
        final RemotePlanetData previous = remotePlanetManager.getPlanetDataByPlanetId(instanceId, planetId);
        final boolean settingsChanged = previous == null || !previous.getSettings().equals(data.getSettings());
        final boolean membersChanged = previous == null || !previous.getMembers().equals(data.getMembers());
        remotePlanetManager.add(instanceId, data);
        // this is done so if this server uses the planet data but the planet is not loaded here it will force
        // it to re-fetch the data from the database where it's now saved with the new changes
        planetDataManager.removeFromCache(planetId);
        // Refresh views only after the new immutable snapshot is installed.
        if (settingsChanged || membersChanged)
            INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
                if (settingsChanged) PlanetSettingsGUI.updateGUIsFor(planetId);
                if (membersChanged) PlanetMemberSettingsGUI.updateGUIsForPlanet(planetId);
            }));
    }
}