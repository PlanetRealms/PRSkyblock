package gg.mylittleplanet.skyblock.player.remote.listener.tp;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTeleportHandleEvent;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlayerTeleportHandleEvent.class)
public class RemotePlayerTeleportHandleListener implements SkyblockRemoteEventSubscriber<RemotePlayerTeleportHandleEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerTeleportHandleEvent event) {
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(event.getPlayerId());
        if (mlpPlayer == null) return;

        mlpPlayer.setRemoteTeleportData(event.getTeleportData());

        // If we're here, we can safely use the online player instance since we got MLPPlayer
        INSTANCE.getPluginMessagingChannel().sendToServer(
                mlpPlayer.getOnlinePlayer(),
                event.getTargetServer()
        );
    }
}
