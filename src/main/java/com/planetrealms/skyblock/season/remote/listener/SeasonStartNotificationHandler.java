package com.planetrealms.skyblock.season.remote.listener;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.season.GlobalSeasonManager;
import com.planetrealms.skyblock.season.remote.communication.SeasonStartNotification;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

@PRNotificationListener(SeasonStartNotification.class)
public class SeasonStartNotificationHandler implements NotificationHandler<SeasonStartNotification> {

    private final GlobalSeasonManager seasonManager = PRSkyblock.INSTANCE.getGlobalSeasonManager();

    @Override
    public void handle(@NotNull SeasonStartNotification event) {
        PRSkyblock.INSTANCE.getTaskScheduler().schedule(Tasks.sync(PRSkyblock.INSTANCE, _ ->
                this.seasonManager.setSwitchingSeasons(false)
        ));
    }
}
