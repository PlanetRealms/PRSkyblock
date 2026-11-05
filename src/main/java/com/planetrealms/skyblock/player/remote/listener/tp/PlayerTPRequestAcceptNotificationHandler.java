package com.planetrealms.skyblock.player.remote.listener.tp;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.player.remote.communication.tp.PlayerTPRequestAcceptNotification;
import com.planetrealms.skyblock.player.tp.PlayerTPRequestManager;
import com.planetrealms.skyblock.player.tp.TPRequest;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(PlayerTPRequestAcceptNotification.class)
public class PlayerTPRequestAcceptNotificationHandler implements NotificationHandler<PlayerTPRequestAcceptNotification> {
    private final PlayerTPRequestManager tpRequestManager = INSTANCE.getPlayerTPRequestManager();

    @Override
    public void handle(@NotNull PlayerTPRequestAcceptNotification event) {
        // The command also invokes this handler locally: keep its state changes immediate
        // on the main thread, while scheduling RabbitMQ callbacks safely.
        if (Bukkit.isPrimaryThread()) {
            this.handleOnMainThread(event);
            return;
        }

        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> this.handleOnMainThread(event)));
    }

    private void handleOnMainThread(@NotNull PlayerTPRequestAcceptNotification event) {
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
