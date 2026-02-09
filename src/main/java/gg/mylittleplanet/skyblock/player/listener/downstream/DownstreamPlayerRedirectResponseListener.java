package gg.mylittleplanet.skyblock.player.listener.downstream;

import gg.mylittleplanet.protocol.event.ProtocolEventSubscriber;
import gg.mylittleplanet.protocol.event.player.connection.DownstreamPlayerRedirectResponseEvent;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.server.ServerTypeManager;
import org.jetbrains.annotations.NotNull;

// FIXME use RPCs when they get merged
@MLPRemoteListener(DownstreamPlayerRedirectResponseEvent.class)
public class DownstreamPlayerRedirectResponseListener implements ProtocolEventSubscriber<DownstreamPlayerRedirectResponseEvent> {
    private final ServerTypeManager serverTypeManager = MLPSkyblock.INSTANCE.getServerTypeManager();

    @Override
    public void onEventInternal(@NotNull DownstreamPlayerRedirectResponseEvent event) {
        this.serverTypeManager.onResponse(event.getPlayerId(), event.getTargetServer());
    }
}
