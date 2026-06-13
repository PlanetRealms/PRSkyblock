package com.planetrealms.skyblock.season.remote.listener;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.season.GlobalSeasonManager;
import com.planetrealms.skyblock.season.remote.event.RemoteSeasonStartEvent;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

@PRRemoteListener(RemoteSeasonStartEvent.class)
public class RemoteSeasonStartListener implements SkyblockRemoteEventSubscriber<RemoteSeasonStartEvent> {

    private final GlobalSeasonManager seasonManager = PRSkyblock.INSTANCE.getGlobalSeasonManager();

    @Override
    public void onEventInternal(@NotNull RemoteSeasonStartEvent event) {
        this.seasonManager.setSwitchingSeasons(false);
    }
}
