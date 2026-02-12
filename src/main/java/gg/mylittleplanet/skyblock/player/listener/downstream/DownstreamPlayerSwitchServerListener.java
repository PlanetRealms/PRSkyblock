package gg.mylittleplanet.skyblock.player.listener.downstream;

import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.protocol.event.ProtocolEventSubscriber;
import gg.mylittleplanet.protocol.event.player.connection.DownstreamPlayerSwitchServerEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(DownstreamPlayerSwitchServerEvent.class)
public class DownstreamPlayerSwitchServerListener implements ProtocolEventSubscriber<DownstreamPlayerSwitchServerEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEventInternal(@NotNull DownstreamPlayerSwitchServerEvent event) {
        final UUID playerId = event.getPlayerId();
        this.playerManager.removeOnlinePlayer(event.getPreviousServer(), playerId);
    }
}
