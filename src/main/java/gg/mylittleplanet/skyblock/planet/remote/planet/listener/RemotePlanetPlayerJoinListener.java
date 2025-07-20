package gg.mylittleplanet.skyblock.planet.remote.planet.listener;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.planet.event.player.RemotePlanetPlayerJoinEvent;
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

// FIXME add a message that a planet member has joined the network
// FIXME add a message that a planet member has left the network
@MLPListener
@MLPRemoteListener(eventType = RemotePlanetPlayerJoinEvent.class)
public class RemotePlanetPlayerJoinListener implements Listener, EventSubscriber<RemotePlanetPlayerJoinEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    // waiting for the player to actually join the server
    private final Cache<UUID, UUID> playerJoinCache = CacheBuilder.newBuilder()
            .maximumSize(100)
            .expireAfterAccess(Duration.ofSeconds(30))
            .build();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerJoinEvent event) {
        final UUID playerId = event.getPlayerId();
        final Player bukkitPlayer = Bukkit.getPlayer(playerId);
        if (bukkitPlayer == null || !bukkitPlayer.isOnline()) {
            // Player is not online, we will warp them when they join
            playerJoinCache.put(playerId, event.getPlanetData().getPlanetId());
            return;
        }

        // Player is online, warp them immediately
        this.joinPlayer(playerId, event.getPlanetData().getPlanetId());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerJoin(PlayerJoinEvent event) {
        final UUID playerId = event.getPlayer().getUniqueId();

        // Check if the player is in the join cache
        final UUID planetId = playerJoinCache.getIfPresent(playerId);
        if (planetId == null) return;

        this.joinPlayer(playerId, planetId);
    }

    private void joinPlayer(@NotNull UUID playerId, @NotNull UUID planetId) {
        // This method is used to warp the player to the specified planet
        planetManager.resolveLocalPlanetInstanceAsync(planetId).thenAccept(planet -> {
            if (planet == null) return;

            final MLPPlayer player = playerManager.get(playerId);
            taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
            planet.joinPlayer(player)
            ));
        });
    }
}