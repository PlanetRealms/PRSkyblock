package gg.mylittleplanet.skyblock.planet.remote.listener;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerJoinEvent;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(eventType = RemotePlanetPlayerJoinEvent.class)
public class RemotePlanetPlayerJoinListener implements Listener, EventSubscriber<RemotePlanetPlayerJoinEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    // waiting for the player to actually join the server
    private final Cache<UUID, RemotePlanetPlayerJoinEvent> playerJoinCache = CacheBuilder.newBuilder()
            .maximumSize(100)
            .expireAfterAccess(Duration.ofSeconds(5))
            .build();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerJoinEvent event) {
        System.out.println("JOIN EVENT RECEIVED");
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();

        final Player bukkitPlayer = Bukkit.getPlayer(playerId);
        if (bukkitPlayer == null || !bukkitPlayer.isOnline()) {
            // Player is not online, we will warp them when they join
            System.out.println("PUT TO CACHE");
            playerJoinCache.put(playerId, event);
            return;
        }

        // Player is online, warp them immediately
        System.out.println("JOIN IMMEDIATELY");
        this.joinPlayer(bukkitPlayer, planetId, event.getTeleportLocation());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerJoin(PlayerJoinEvent event) {
        System.out.println("JOIN EVENT");
        final Player player = event.getPlayer();
        final UUID playerId = player.getUniqueId();

        // Check if the player is in the join cache
        final RemotePlanetPlayerJoinEvent remoteEvent = playerJoinCache.getIfPresent(playerId);
        if (remoteEvent == null) return;

        this.joinPlayer(player, remoteEvent.getPlanetId(), remoteEvent.getTeleportLocation());
    }

    private void joinPlayer(@NotNull Player player, @NotNull UUID planetId, @Nullable LocationData teleportLoc) {
        // This method is used to warp the player to the specified planet
        planetManager.resolveLocalPlanetInstanceAsync(planetId).thenAccept(planet -> {
            if (planet == null) return;

            planet.joinPlayer(player, teleportLoc != null ? teleportLoc.toBukkitLocation() : null);
        }).exceptionally(e -> {
            ErrorLog.unexpectedError(player, "Failed to join planet for player " + player.getName() + " (UUID: " + player.getUniqueId() + ")", e);
            return null;
        });
    }
}