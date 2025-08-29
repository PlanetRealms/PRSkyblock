package gg.mylittleplanet.skyblock.season.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.season.GlobalSeasonManager;
import gg.mylittleplanet.skyblock.season.remote.event.RemoteSeasonStartEvent;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(eventType = RemoteSeasonStartEvent.class)
public class RemoteSeasonStartListener implements EventSubscriber<RemoteSeasonStartEvent> {

    private final GlobalSeasonManager seasonManager = MLPSkyblock.INSTANCE.getGlobalSeasonManager();

    @Override
    public void onEvent(@NotNull RemoteSeasonStartEvent event) throws Throwable {
        this.seasonManager.setSwitchingSeasons(false);
    }
}
