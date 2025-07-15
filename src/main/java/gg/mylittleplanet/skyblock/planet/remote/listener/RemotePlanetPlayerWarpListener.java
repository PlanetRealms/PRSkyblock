package gg.mylittleplanet.skyblock.planet.remote.listener;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetPlayerWarpEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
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

// FIXME adapt the changes from here to RemotePlanetPlayerJoinListener as well
@MLPListener
@MLPRemoteListener(eventType = RemotePlanetPlayerWarpEvent.class)
public class RemotePlanetPlayerWarpListener implements Listener, EventSubscriber<RemotePlanetPlayerWarpEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    // waiting for the player to actually join the server
    private final Cache<UUID, UUID> playerJoinCache = CacheBuilder.newBuilder()
            .maximumSize(100)
            .expireAfterAccess(Duration.ofSeconds(30))
            .build();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerWarpEvent event) {
        System.out.println("WARP EVENT");
        final UUID playerId = event.getPlayerId();
        final Player bukkitPlayer = Bukkit.getPlayer(playerId);
        System.out.println("PLAYER ONLINE: " + (bukkitPlayer != null && bukkitPlayer.isOnline()));
        if (bukkitPlayer == null || !bukkitPlayer.isOnline()) {
            // Player is not online, we will warp them when they join
            playerJoinCache.put(playerId, event.getPlanetData().planetId());
            return;
        }

        // Player is online, warp them immediately
        this.warpPlayer(playerId, event.getPlanetData().planetId());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerWarp(PlayerJoinEvent event) {
        System.out.println("JOIN EVENT");
        final UUID playerId = event.getPlayer().getUniqueId();

        // Check if the player is in the join cache
        final UUID planetId = playerJoinCache.getIfPresent(playerId);
        if (planetId == null) return;

        this.warpPlayer(playerId, planetId);
    }

    private void warpPlayer(@NotNull UUID playerId, @NotNull UUID planetId) {
        System.out.println("TRY RESOLVE PLAYER WARP");
        // This method is used to warp the player to the specified planet
        planetManager.resolveLocalPlanetInstanceAsync(planetId).thenAccept(planet -> {
            System.out.println("RESOLVED WARP PLANET: " + planet);
            if (planet == null) return;

            final MLPPlayer player = playerManager.get(playerId);
            planet.warpPlayer(player);
            System.out.println("WARPED PLAYER: " + player.getPlayerName() + " to planet: " + planet.getPlanetData().getPlanetId());
        });
    }
}