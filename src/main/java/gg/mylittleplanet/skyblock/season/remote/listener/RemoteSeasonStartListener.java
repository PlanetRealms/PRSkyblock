package gg.mylittleplanet.skyblock.season.remote.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.season.GlobalSeasonManager;
import gg.mylittleplanet.skyblock.season.remote.event.RemoteSeasonStartEvent;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(RemoteSeasonStartEvent.class)
public class RemoteSeasonStartListener implements SkyblockRemoteEventSubscriber<RemoteSeasonStartEvent> {

    private final GlobalSeasonManager seasonManager = MLPSkyblock.INSTANCE.getGlobalSeasonManager();

    @Override
    public void onEventInternal(@NotNull RemoteSeasonStartEvent event) {
        this.seasonManager.setSwitchingSeasons(false);
    }
}
