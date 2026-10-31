package com.planetrealms.skyblock.player.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.skyblock.player.remote.event.RemotePlayerDataModifyEvent;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlayerDataModifyEvent.class)
public class RemotePlayerDataModifyListener implements SkyblockRemoteEventSubscriber<RemotePlayerDataModifyEvent> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerDataModifyEvent event) {
        final UUID playerId = event.getPlayerId();

        final RemotePlayerData data = event.getData();

        if (!event.isUnloading()) {
            this.playerManager.addOnlinePlayer(event.getOriginServerId(), data);
            this.playerManager.setPlayerPlanetId(playerId, data.getPlanetId());
        }
    }
}
