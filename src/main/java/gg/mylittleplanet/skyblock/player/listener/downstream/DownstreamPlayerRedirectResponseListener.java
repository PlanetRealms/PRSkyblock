package gg.mylittleplanet.skyblock.player.listener.downstream;

import gg.mylittleplanet.protocol.event.player.connection.DownstreamPlayerRedirectResponseEvent;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.server.ServerTypeManager;
import gg.mylittleplanet.skyblock.event.DownstreamEventSubscriber;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(DownstreamPlayerRedirectResponseEvent.class)
public class DownstreamPlayerRedirectResponseListener implements DownstreamEventSubscriber<DownstreamPlayerRedirectResponseEvent> {
    private final ServerTypeManager serverTypeManager = MLPSkyblock.INSTANCE.getServerTypeManager();

    @Override
    public void onEventInternal(@NotNull DownstreamPlayerRedirectResponseEvent event) {
        this.serverTypeManager.onResponse(event.getPlayerId(), event.getTargetServer());
    }
}
