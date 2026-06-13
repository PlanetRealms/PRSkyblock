package com.planetrealms.skyblock.player.listener.downstream;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.event.ProtocolEventSubscriber;
import com.planetrealms.protocol.event.player.connection.DownstreamPlayerSwitchServerEvent;
import com.planetrealms.skyblock.player.PRPlayerManager;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(DownstreamPlayerSwitchServerEvent.class)
public class DownstreamPlayerSwitchServerListener implements ProtocolEventSubscriber<DownstreamPlayerSwitchServerEvent> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEventInternal(@NotNull DownstreamPlayerSwitchServerEvent event) {
        final UUID playerId = event.getPlayerId();
        this.playerManager.removeOnlinePlayer(event.getPreviousServer(), playerId);
    }
}
