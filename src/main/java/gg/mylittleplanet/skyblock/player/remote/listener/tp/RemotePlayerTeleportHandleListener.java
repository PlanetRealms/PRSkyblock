package gg.mylittleplanet.skyblock.player.remote.listener.tp;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTeleportHandleEvent;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlayerTeleportHandleEvent.class)
public class RemotePlayerTeleportHandleListener implements EventSubscriber<RemotePlayerTeleportHandleEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEvent(@NotNull RemotePlayerTeleportHandleEvent event) {
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(event.getPlayerId());
        if (mlpPlayer == null) return;

        mlpPlayer.setRemoteTeleportData(event.getTeleportData());

        INSTANCE.getPluginMessagingChannel().sendToServer(
                Bukkit.getOnlinePlayers().stream().findFirst().orElseThrow(),
                mlpPlayer.getPlayerName(),
                event.getTargetServer()
        );
    }
}
