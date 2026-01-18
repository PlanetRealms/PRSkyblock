package gg.mylittleplanet.skyblock.player.remote.listener;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerForwardEvent;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlayerForwardEvent.class)
public class RemotePlayerForwardListener implements SkyblockRemoteEventSubscriber<RemotePlayerForwardEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerForwardEvent event) {
        final MLPPlayer mlpPlayer = event.getPlayerData();
        final UUID playerId = event.getPlayerId();

        this.playerManager.add(playerId, mlpPlayer);
    }
}
