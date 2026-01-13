package gg.mylittleplanet.skyblock.player.remote.listener.tp;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTPRequestAcceptEvent;
import gg.mylittleplanet.skyblock.player.tp.PlayerTPRequestManager;
import gg.mylittleplanet.skyblock.player.tp.TPRequest;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlayerTPRequestAcceptEvent.class)
public class RemotePlayerTPRequestAcceptListener implements EventSubscriber<RemotePlayerTPRequestAcceptEvent> {
    private final PlayerTPRequestManager tpRequestManager = INSTANCE.getPlayerTPRequestManager();

    @Override
    public void onEvent(@NotNull RemotePlayerTPRequestAcceptEvent event) {
        final TPRequest request = event.getRequest();
        final UUID requestSenderId = request.senderId();

        tpRequestManager.removeTPRequest(request);

        if (event.getTargetServer().equals(INSTANCE.getServerId())) {
            final Player requestSender = Bukkit.getPlayer(requestSenderId);
            if (requestSender == null) {
                ErrorLog.unexpectedError(
                        DebugSourceImpl.PLAYER_TP,
                        "Tried to accept TP request on server where sender is offline"
                );
                return;
            }
            tpRequestManager.notifyAboutRequestAccepted(request);
        }
    }
}
