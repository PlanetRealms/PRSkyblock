package gg.mylittleplanet.skyblock.season.remote.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.season.GlobalSeasonData;
import gg.mylittleplanet.skyblock.season.GlobalSeasonManager;
import gg.mylittleplanet.skyblock.season.remote.event.RemoteSeasonEndEvent;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemoteSeasonEndEvent.class)
public class RemoteSeasonEndListener implements SkyblockRemoteEventSubscriber<RemoteSeasonEndEvent> {
    private final GlobalSeasonManager seasonManager = INSTANCE.getGlobalSeasonManager();

    @Override
    public void onEventInternal(@NotNull RemoteSeasonEndEvent event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final GlobalSeasonData data = event.getData();
            this.seasonManager.add(data.getSeasonNumber(), data);
            this.seasonManager.setSwitchingSeasons(true);

            Bukkit.getOnlinePlayers().forEach(player ->
                    INSTANCE.getPluginMessagingChannel().kickPlayer(
                            player,
                            player.getName(),
                            ColorUtils.color(MLPMessages.SEASON_END_KICK.get())
                    )
            );
        }));

    }
}
