package com.planetrealms.skyblock.player.listener.downstream;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.protocol.communication.player.connection.PlayerUnloadRequest;
import com.planetrealms.protocol.communication.player.connection.PlayerUnloadResult;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.event.PRPlayerQuitEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(PlayerUnloadRequest.class)
public final class PlayerUnloadRequestHandler implements RequestHandler<PlayerUnloadRequest, PlayerUnloadResult> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public CompletableFuture<PlayerUnloadResult> handle(PlayerUnloadRequest request) {
        final UUID playerId = request.getPlayerId();
        final PRPlayer prPlayer = this.playerManager.getAndRemove(playerId);
        if (prPlayer == null) {
            return CompletableFuture.completedFuture(new PlayerUnloadResult(playerId, null));
        }

        final Player player = Bukkit.getPlayer(playerId);
        final PlanetInstance instance = player == null
                ? null
                : this.planetManager.getInstanceFromWorld(player.getWorld().getName());
        final UUID lastPlanet = instance == null ? null : instance.getPlanetId();

        new PRPlayerQuitEvent(prPlayer, request.isSwitchingServers()).callEvent();
        this.playerManager.saveValue(prPlayer);
        return CompletableFuture.completedFuture(new PlayerUnloadResult(playerId, lastPlanet));
    }
}
