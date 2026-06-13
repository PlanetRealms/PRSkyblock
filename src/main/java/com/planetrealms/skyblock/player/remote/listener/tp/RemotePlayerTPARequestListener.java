package com.planetrealms.skyblock.player.remote.listener.tp;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.player.remote.event.tp.RemotePlayerTPARequestEvent;
import com.planetrealms.skyblock.player.tp.PlayerTPRequestManager;
import com.planetrealms.skyblock.player.tp.TPRequest;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlayerTPARequestEvent.class)
public class RemotePlayerTPARequestListener implements SkyblockRemoteEventSubscriber<RemotePlayerTPARequestEvent> {
    private final PlayerTPRequestManager tpRequestManager = INSTANCE.getPlayerTPRequestManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerTPARequestEvent event) {
        final TPRequest request = event.getTpRequest();

        tpRequestManager.addTPRequest(request);

        if (event.getTargetServer().equals(INSTANCE.getServerId()))
            tpRequestManager.notifyAboutRequestReceived(request);
    }
}
