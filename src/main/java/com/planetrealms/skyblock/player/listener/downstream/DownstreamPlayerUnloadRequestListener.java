package com.planetrealms.skyblock.player.listener.downstream;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.event.ProtocolRPCEventSubscriber;
import com.planetrealms.protocol.event.player.connection.DownstreamPlayerUnloadRequestEvent;
import com.planetrealms.protocol.event.player.connection.UpstreamPlayerUnloadedEvent;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.event.PRPlayerQuitEvent;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(DownstreamPlayerUnloadRequestEvent.class)
public class DownstreamPlayerUnloadRequestListener implements ProtocolRPCEventSubscriber<DownstreamPlayerUnloadRequestEvent> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull DownstreamPlayerUnloadRequestEvent event) {
        final UUID playerId = event.getPlayerId();

        final PRPlayer PRPlayer = this.playerManager.getAndRemove(playerId);

        final Player player = Bukkit.getPlayer(event.getPlayerId());
        final World world = player.getWorld();

        final PlanetInstance instance = this.planetManager.getInstanceFromWorld(world.getName());
        UUID lastPlanet = null;
        if (instance != null)
            lastPlanet = instance.getPlanetId();

        new PRPlayerQuitEvent(PRPlayer, event.isSwitchingServers()).callEvent();

        this.playerManager.saveValue(PRPlayer);

        return CompletableFuture.completedFuture(
                RPCResponse.forEvent(
                        event,
                        new UpstreamPlayerUnloadedEvent(playerId, lastPlanet)
                )
        );
    }
}
