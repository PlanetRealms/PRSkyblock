package com.planetrealms.skyblock.player.listener.downstream;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.protocol.communication.player.connection.PlayerDisconnectNotification;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.task.Tasks;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(PlayerDisconnectNotification.class)
public final class PlayerDisconnectHandler implements NotificationHandler<PlayerDisconnectNotification> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void handle(PlayerDisconnectNotification notification) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
            final UUID playerId = notification.getPlayerId();
            this.playerManager.removeFromNetwork(playerId);

            final UUID planetId = this.playerManager.getPlanetIdForPlayer(playerId);
            final PlanetInstance planet = this.planetManager.get(planetId);
            if (planet != null) {
                planet.removeOnlineMember(playerId);
            }
        }));
    }
}
