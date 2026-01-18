package gg.mylittleplanet.skyblock.planet.remote.listener.player.member;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerWarpEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.PlanetWarpCmdExecutor.handlePlayerWarp;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.PlanetWarpCmdExecutor.notifyMembersAboutWarpUse;

// FIXME this!
@MLPListener
@MLPRemoteListener(RemotePlanetPlayerWarpEvent.class)
public class RemotePlanetPlayerWarpListener implements Listener, PlanetEventSubscriber<RemotePlanetPlayerWarpEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    // waiting for the player to actually join the server
    private final Cache<UUID, UUID> playerJoinCache = CacheBuilder.newBuilder()
            .maximumSize(250)
            .expireAfterAccess(Duration.ofSeconds(20))
            .build();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerWarpEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();
        final String targetServer = event.getRemoteServer();

        if (targetServer.equals(INSTANCE.getServerId())) {
            final Player bukkitPlayer = Bukkit.getPlayer(playerId);
            if (bukkitPlayer == null || !bukkitPlayer.isOnline()) {
                // Player is not online, we will warp them when they join
                playerJoinCache.put(playerId, planetId);
                return;
            }
            // Player is online, warp them immediately
            this.warpPlayer(bukkitPlayer, planetId);
        }

        // notify members of the planet about the warp use
        final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
        notifyMembersAboutWarpUse(remotePlanetData.getMembersUUIDs(true), playerId);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerJoin(MLPPlayerJoinEvent event) {
        final MLPPlayer player = event.getPlayer();
        final UUID playerId = player.getPlayerId();

        // Check if the player is in the join cache
        final UUID planetId = playerJoinCache.getIfPresent(playerId);
        if (planetId == null) return;

        this.warpPlayer(player.getOnlinePlayer(), planetId);
    }

    private void warpPlayer(@NotNull Player player, @NotNull UUID planetId) {
        // This method is used to warp the player to the specified planet
        // FIXME maybe not resolve but just get from cache? Should be enough
        planetManager.resolveLocalPlanetInstanceAsync(null, planetId).thenAccept(planet -> {
            if (planet == null) return;

            final String targetName = playerManager.getPlayerNameByIdSafe(planetId);
            handlePlayerWarp(player, planet, targetName);
        }).exceptionally(throwable -> {
            ErrorLog.unexpectedError(
                    DebugSourceImpl.PLANET_INSTANCE,
                    player,
                    "Failed to warp player to planet",
                    throwable
            );
            return null;
        });
    }
}