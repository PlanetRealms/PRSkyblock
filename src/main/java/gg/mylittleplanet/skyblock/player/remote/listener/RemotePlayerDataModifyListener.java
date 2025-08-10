package gg.mylittleplanet.skyblock.player.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerDataModifyEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(eventType = RemotePlayerDataModifyEvent.class)
public class RemotePlayerDataModifyListener implements EventSubscriber<RemotePlayerDataModifyEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEvent(@NotNull RemotePlayerDataModifyEvent event) {
        final RemotePlayerData data = event.getData();
        this.playerManager.addOnlinePlayer(event.getInstanceId(), data);
    }
}
