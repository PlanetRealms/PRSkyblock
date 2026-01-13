package gg.mylittleplanet.skyblock.player.remote.listener.tp;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.protocol.location.LocationData;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTeleportEvent;
import gg.mylittleplanet.toolkit.utils.LocationDataParser;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.UUID;

@MLPListener
@MLPRemoteListener(RemotePlayerTeleportEvent.class)
public class RemotePlayerTeleportListener implements Listener, EventSubscriber<RemotePlayerTeleportEvent> {
    // waiting for the player to actually join the server
    private final Cache<UUID, LocationData> playerJoinCache = CacheBuilder.newBuilder()
            .maximumSize(250)
            .expireAfterAccess(Duration.ofSeconds(20))
            .build();

    @Override
    public void onEvent(@NotNull RemotePlayerTeleportEvent event) {
        final UUID playerId = event.getPlayerId();
        final LocationData location = event.getLocationData();

        final Player bukkitPlayer = Bukkit.getPlayer(playerId);
        if (bukkitPlayer == null || !bukkitPlayer.isOnline()) {
            // Player is not online, we will tp them when they join
            playerJoinCache.put(playerId, location);
            return;
        }
        // Player is online, tp them immediately
        bukkitPlayer.teleportAsync(LocationDataParser.toBukkitLocation((location)));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerJoin(MLPPlayerJoinEvent event) {
        final MLPPlayer player = event.getPlayer();
        final UUID playerId = player.getPlayerId();

        // Check if the player is in the join cache
        final LocationData location = playerJoinCache.getIfPresent(playerId);
        if (location == null) return;

        player.getOnlinePlayer().teleportAsync(LocationDataParser.toBukkitLocation(location));
    }
}