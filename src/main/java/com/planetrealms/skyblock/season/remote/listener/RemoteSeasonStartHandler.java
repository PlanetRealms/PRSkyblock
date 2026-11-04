package com.planetrealms.skyblock.season.remote.listener;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.season.GlobalSeasonManager;
import com.planetrealms.skyblock.season.remote.event.RemoteSeasonStartEvent;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

@PRNotificationListener(RemoteSeasonStartEvent.class)
public class RemoteSeasonStartHandler implements NotificationHandler<RemoteSeasonStartEvent> {

    private final GlobalSeasonManager seasonManager = PRSkyblock.INSTANCE.getGlobalSeasonManager();

    @Override
    public void handle(@NotNull RemoteSeasonStartEvent event) {
        PRSkyblock.INSTANCE.getTaskScheduler().schedule(Tasks.sync(PRSkyblock.INSTANCE, _ ->
                this.seasonManager.setSwitchingSeasons(false)
        ));
    }
}
