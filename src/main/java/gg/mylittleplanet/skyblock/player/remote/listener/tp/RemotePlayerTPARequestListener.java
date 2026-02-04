package gg.mylittleplanet.skyblock.player.remote.listener.tp;

import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTPARequestEvent;
import gg.mylittleplanet.skyblock.player.tp.PlayerTPRequestManager;
import gg.mylittleplanet.skyblock.player.tp.TPRequest;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlayerTPARequestEvent.class)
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
