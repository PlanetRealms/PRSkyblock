package gg.mylittleplanet.skyblock.player.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPConfig;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerForwardEvent;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerJoinEvent;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerType;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.net.URL;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.proxy.backend_bound.listener.ProxyPlayerNetworkPostJoinListener.teleportToLastLoc;

@MLPRemoteListener(RemotePlayerForwardEvent.class)
public class RemotePlayerForwardListener implements EventSubscriber<RemotePlayerForwardEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEvent(@NotNull RemotePlayerForwardEvent event) {
        final MLPPlayer mlpPlayer = event.getPlayerData();
        final UUID playerId = event.getPlayerId();
        this.playerManager.add(playerId, mlpPlayer);

        final CompletableFuture<Player> future = new CompletableFuture<>();
        this.playerManager.getWaitingForPlayer().put(playerId, future);

        future.thenAccept(player -> {
            System.out.println("Forwarded join!");

            final RemoteServerType serverType = MLPConfig.SERVER_TYPE.get();
            final LocationData previousLocation = mlpPlayer.getLastSeenLocations().get(serverType);

            teleportToLastLoc(mlpPlayer, serverType, previousLocation);

            new MLPPlayerJoinEvent(mlpPlayer, false).callEvent(); // this is guaranteed to be false since it was a forwarded one

            final URL skinUrl = player.getPlayerProfile().getTextures().getSkin();

            INSTANCE.getRemoteEventBus().post(new RemotePlayerJoinEvent(
                    RemotePlayerData.of(mlpPlayer),
                    mlpPlayer.getPlayerName(),
                    skinUrl,
                    mlpPlayer.getPlayerName(),
                    false
            ));
        });
    }
}
