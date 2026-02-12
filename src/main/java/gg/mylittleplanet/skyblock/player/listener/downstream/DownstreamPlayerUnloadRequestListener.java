package gg.mylittleplanet.skyblock.player.listener.downstream;

import gg.mylittleplanet.event.impl.rabbitmq.rpc.RPCResponse;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.protocol.event.ProtocolRPCEventSubscriber;
import gg.mylittleplanet.protocol.event.player.connection.DownstreamPlayerUnloadRequestEvent;
import gg.mylittleplanet.protocol.event.player.connection.UpstreamPlayerUnloadedEvent;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerQuitEvent;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(DownstreamPlayerUnloadRequestEvent.class)
public class DownstreamPlayerUnloadRequestListener implements ProtocolRPCEventSubscriber<DownstreamPlayerUnloadRequestEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull DownstreamPlayerUnloadRequestEvent event) {
        final UUID playerId = event.getPlayerId();

        final MLPPlayer mlpPlayer = this.playerManager.getAndRemove(playerId);

        final Player player = Bukkit.getPlayer(event.getPlayerId());
        final World world = player.getWorld();

        final PlanetInstance instance = this.planetManager.getInstanceFromWorld(world.getName());
        UUID lastPlanet = null;
        if (instance != null)
            lastPlanet = instance.getPlanetId();

        new MLPPlayerQuitEvent(mlpPlayer, event.isSwitchingServers()).callEvent();

        this.playerManager.saveValue(mlpPlayer);

        return CompletableFuture.completedFuture(
                RPCResponse.forEvent(
                        event,
                        new UpstreamPlayerUnloadedEvent(playerId, lastPlanet)
                )
        );
    }
}
