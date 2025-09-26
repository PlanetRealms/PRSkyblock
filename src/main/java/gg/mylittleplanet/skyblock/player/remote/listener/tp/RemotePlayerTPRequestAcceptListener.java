package gg.mylittleplanet.skyblock.player.remote.listener.tp;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTPRequestAcceptEvent;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.skyblock.player.tp.TPRequest;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlayerTPRequestAcceptEvent.class)
public class RemotePlayerTPRequestAcceptListener implements EventSubscriber<RemotePlayerTPRequestAcceptEvent> {
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    @Override
    public void onEvent(@NotNull RemotePlayerTPRequestAcceptEvent event) {
        final TPRequest request = event.getRequest();
        final UUID requestSenderId = request.senderId();

        System.out.println("BEFORE REMOVE = " + teleportManager.getPendingRequests().size());
        System.out.println("REMOVED = " + teleportManager.removeTPRequest(request));
        System.out.println("AFTER REMOVE = " + teleportManager.getPendingRequests().size());

        if (event.getTargetServer().equals(INSTANCE.getServerId())) {
            final Player requestSender = Bukkit.getPlayer(requestSenderId);
            if (requestSender == null) {
                ErrorLog.unexpectedError("Tried to accept TP request on server where sender is offline");
                return;
            }
            teleportManager.notifyAboutRequestAccepted(request);
        }
    }
}
