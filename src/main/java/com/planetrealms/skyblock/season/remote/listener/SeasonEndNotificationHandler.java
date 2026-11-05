package com.planetrealms.skyblock.season.remote.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.season.GlobalSeasonData;
import com.planetrealms.skyblock.season.GlobalSeasonManager;
import com.planetrealms.skyblock.season.remote.communication.SeasonEndNotification;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(SeasonEndNotification.class)
public class SeasonEndNotificationHandler implements NotificationHandler<SeasonEndNotification> {
    private final GlobalSeasonManager seasonManager = INSTANCE.getGlobalSeasonManager();

    @Override
    public void handle(@NotNull SeasonEndNotification event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final GlobalSeasonData data = event.getData();
            this.seasonManager.add(data.getSeasonNumber(), data);
            this.seasonManager.setSwitchingSeasons(true);

            Bukkit.getOnlinePlayers().forEach(player ->
                    INSTANCE.getPluginMessagingChannel().kickPlayer(
                            player,
                            player.getName(),
                            ColorUtils.color(PRMessages.SEASON_END_KICK.get())
                    )
            );
        }));

    }
}
