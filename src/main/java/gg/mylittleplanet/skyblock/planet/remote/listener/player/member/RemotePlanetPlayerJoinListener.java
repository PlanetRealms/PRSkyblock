package gg.mylittleplanet.skyblock.planet.remote.listener.player.member;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.location.LocationData;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.utils.LocationDataParser;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlanetPlayerJoinEvent.class)
public class RemotePlanetPlayerJoinListener implements Listener, PlanetEventSubscriber<RemotePlanetPlayerJoinEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    // waiting for the player to actually join the server
    private final Cache<UUID, RemotePlanetPlayerJoinEvent> playerJoinCache = CacheBuilder.newBuilder()
            .maximumSize(250)
            .expireAfterAccess(Duration.ofSeconds(20))
            .build();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerJoinEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();

        final Player bukkitPlayer = Bukkit.getPlayer(playerId);
        if (bukkitPlayer == null || !bukkitPlayer.isOnline()) {
            // Player is not online, we will warp them when they join
            playerJoinCache.put(playerId, event);
            return;
        }

        // Player is online, warp them immediately
        this.joinPlayer(bukkitPlayer, planetId, event.getTeleportLocation());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerJoin(MLPPlayerJoinEvent event) {
        final MLPPlayer player = event.getPlayer();
        final UUID playerId = player.getPlayerId();

        // Check if the player is in the join cache
        final RemotePlanetPlayerJoinEvent remoteEvent = playerJoinCache.getIfPresent(playerId);
        if (remoteEvent == null) return;

        this.joinPlayer(player.getOnlinePlayer(), remoteEvent.getPlanetId(), remoteEvent.getTeleportLocation());
        playerJoinCache.invalidate(playerId);
    }

    private void joinPlayer(@NotNull Player player, @NotNull UUID planetId, @Nullable LocationData teleportLoc) {
        // This method is used to warp the player to the specified planet
        System.out.println("Joining player");
        planetManager.resolveLocalPlanetInstanceAsync(player, planetId).thenAccept(planet -> {
            if (planet == null) {
                DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE, "Player " + player.getName() + " (UUID: " + player.getUniqueId() + ") tried to join planet " + planetId + ", but the planet could not be found.");
                return;
            }

            planet.joinPlayer(player, teleportLoc != null
                    ? LocationDataParser.toBukkitLocation(teleportLoc)
                    : null
            );
        }).exceptionally(e -> {
            ErrorLog.unexpectedError(
                    DebugSourceImpl.PLANET_INSTANCE,
                    player,
                    "Failed to join planet for player " + player.getName() + " (UUID: " + player.getUniqueId() + ")",
                    e
            );
            return null;
        });
    }
}