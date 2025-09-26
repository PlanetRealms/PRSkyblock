package gg.mylittleplanet.skyblock.player.remote.listener.tp;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTPARequestEvent;
import gg.mylittleplanet.skyblock.player.tp.PlayerTPRequestManager;
import gg.mylittleplanet.skyblock.player.tp.TPRequest;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlayerTPARequestEvent.class)
public class RemotePlayerTPARequestListener implements EventSubscriber<RemotePlayerTPARequestEvent> {
    private final PlayerTPRequestManager tpRequestManager = INSTANCE.getPlayerTPRequestManager();

    @Override
    public void onEvent(@NotNull RemotePlayerTPARequestEvent event) {
        final TPRequest request = event.getTpRequest();

        tpRequestManager.addTPRequest(request);

        if (event.getTargetServer().equals(INSTANCE.getServerId()))
            tpRequestManager.notifyAboutRequestReceived(request);
    }
}
