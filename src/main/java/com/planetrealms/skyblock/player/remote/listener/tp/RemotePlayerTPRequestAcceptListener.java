package com.planetrealms.skyblock.player.remote.listener.tp;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.player.remote.event.tp.RemotePlayerTPRequestAcceptEvent;
import com.planetrealms.skyblock.player.tp.PlayerTPRequestManager;
import com.planetrealms.skyblock.player.tp.TPRequest;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlayerTPRequestAcceptEvent.class)
public class RemotePlayerTPRequestAcceptListener implements SkyblockRemoteEventSubscriber<RemotePlayerTPRequestAcceptEvent> {
    private final PlayerTPRequestManager tpRequestManager = INSTANCE.getPlayerTPRequestManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerTPRequestAcceptEvent event) {
        final TPRequest request = event.getRequest();
        final UUID requestSenderId = request.senderId();

        tpRequestManager.removeTPRequest(request);

        if (event.getTargetServer().equals(INSTANCE.getServerId())) {
            final Player requestSender = Bukkit.getPlayer(requestSenderId);
            if (requestSender == null) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.PLAYER_TP,
                        "Tried to accept TP request on server where sender is offline"
                );
                return;
            }
            tpRequestManager.notifyAboutRequestAccepted(request);
        }
    }
}
