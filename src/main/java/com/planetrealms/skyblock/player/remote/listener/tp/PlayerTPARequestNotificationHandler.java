package com.planetrealms.skyblock.player.remote.listener.tp;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.player.remote.communication.tp.PlayerTPARequestNotification;
import com.planetrealms.skyblock.player.tp.PlayerTPRequestManager;
import com.planetrealms.skyblock.player.tp.TPRequest;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(PlayerTPARequestNotification.class)
public class PlayerTPARequestNotificationHandler implements NotificationHandler<PlayerTPARequestNotification> {
    private final PlayerTPRequestManager tpRequestManager = INSTANCE.getPlayerTPRequestManager();

    @Override
    public void handle(@NotNull PlayerTPARequestNotification event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
            final TPRequest request = event.getTpRequest();
            tpRequestManager.addTPRequest(request);
            if (event.getTargetServer().equals(INSTANCE.getServerId()))
                tpRequestManager.notifyAboutRequestReceived(request);
        }));
    }
}
