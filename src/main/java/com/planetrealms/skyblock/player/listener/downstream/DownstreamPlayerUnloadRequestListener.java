package com.planetrealms.skyblock.player.listener.downstream;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.event.ProtocolRPCEventSubscriber;
import com.planetrealms.protocol.event.player.connection.DownstreamPlayerUnloadRequestEvent;
import com.planetrealms.protocol.event.player.connection.UpstreamPlayerUnloadedEvent;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.LeaderboardType;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.event.PRPlayerQuitEvent;
import com.planetrealms.skyblock.player.remote.event.RemotePlayerPlaytimeUpdateEvent;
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

        final PRPlayer prPlayer = this.playerManager.getAndRemove(playerId);

        final Player player = Bukkit.getPlayer(event.getPlayerId());
        final World world = player.getWorld();

        final PlanetInstance instance = this.planetManager.getInstanceFromWorld(world.getName());
        UUID lastPlanet = null;
        if (instance != null)
            lastPlanet = instance.getPlanetId();

        new PRPlayerQuitEvent(prPlayer, event.isSwitchingServers()).callEvent();

        final long playtime = prPlayer.getTotalPlayTimeMillis();
        final AbstractLeaderboard leaderboard = INSTANCE.getLeaderboardManager().getLeaderboard(LeaderboardType.PLAYER_PLAYTIME.name());
        if (leaderboard != null)
            leaderboard.modifyEntry(LeaderboardEntry.forPlayerPlaytime(prPlayer), playtime);

        INSTANCE.getRemoteEventBus().post(new RemotePlayerPlaytimeUpdateEvent(playerId, playtime));
        this.playerManager.saveValue(prPlayer);

        return CompletableFuture.completedFuture(
                RPCResponse.forEvent(
                        event,
                        new UpstreamPlayerUnloadedEvent(playerId, lastPlanet)
                )
        );
    }
}
