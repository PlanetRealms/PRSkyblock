package gg.mylittleplanet.skyblock.planet.remote.listener;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerWarpEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.handlePlayerWarp;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.notifyMembersAboutWarpUse;

@MLPListener
@MLPRemoteListener(eventType = RemotePlanetPlayerWarpEvent.class)
public class RemotePlanetPlayerWarpListener implements Listener, EventSubscriber<RemotePlanetPlayerWarpEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    // waiting for the player to actually join the server
    private final Cache<UUID, UUID> playerJoinCache = CacheBuilder.newBuilder()
            .maximumSize(100)
            .expireAfterAccess(Duration.ofSeconds(30))
            .build();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerWarpEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();

        if (event.getTargetServer().equals(INSTANCE.getServerId())) {
            final Player bukkitPlayer = Bukkit.getPlayer(playerId);
            if (bukkitPlayer == null || !bukkitPlayer.isOnline()) {
                // Player is not online, we will warp them when they join
                playerJoinCache.put(playerId, planetId);
                return;
            }
            // Player is online, warp them immediately
            this.warpPlayer(playerId, planetId);
        }

        // notify members of the planet about the warp use
        final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(event.getInstanceId(), planetId);
        notifyMembersAboutWarpUse(remotePlanetData.getMembers(true), playerId);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerJoin(PlayerJoinEvent event) {
        final UUID playerId = event.getPlayer().getUniqueId();

        // Check if the player is in the join cache
        final UUID planetId = playerJoinCache.getIfPresent(playerId);
        if (planetId == null) return;

        this.warpPlayer(playerId, planetId);
    }

    private void warpPlayer(@NotNull UUID playerId, @NotNull UUID planetId) {
        // This method is used to warp the player to the specified planet
        planetManager.resolveLocalPlanetInstanceAsync(planetId).thenAccept(planet -> {
            if (planet == null) return;

            final MLPPlayer player = playerManager.get(playerId);

            final String targetName = playerManager.getPlayerNameById(playerId);
            if (targetName == null) return;

            // FIXME does this really need to be sync?
            taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> handlePlayerWarp(player, planet, targetName)));
        });
    }
}