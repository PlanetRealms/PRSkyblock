package gg.mylittleplanet.skyblock.player.remote.listener.tp;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTeleportToPlayerEvent;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.UUID;

@MLPListener
@MLPRemoteListener(RemotePlayerTeleportToPlayerEvent.class)
public class RemotePlayerTeleportToPlayerListener implements Listener, EventSubscriber<RemotePlayerTeleportToPlayerEvent> {
    // waiting for the player to actually join the server
    private final Cache<UUID, UUID> playerJoinCache = CacheBuilder.newBuilder()
            .maximumSize(250)
            .expireAfterAccess(Duration.ofSeconds(20))
            .build();

    @Override
    public void onEvent(@NotNull RemotePlayerTeleportToPlayerEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID targetId = event.getTargetId();

        final Player bukkitPlayer = Bukkit.getPlayer(playerId);
        if (bukkitPlayer == null || !bukkitPlayer.isOnline()) {
            // Player is not online, we will tp them when they join
            playerJoinCache.put(playerId, targetId);
            return;
        }

        final Player targetPlayer = Bukkit.getPlayer(targetId);
        if (targetPlayer == null || !targetPlayer.isOnline()) {
            ErrorLog.unexpectedError(
                    DebugSourceImpl.PLAYER_TP,
                    "Tried to teleport player " + playerId + " to offline player " + targetId
            );
            return;
        }
        final Location targetLocation = targetPlayer.getLocation().clone();

        // Player is online, tp them immediately
        bukkitPlayer.teleportAsync(targetLocation);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerJoin(MLPPlayerJoinEvent event) {
        final MLPPlayer player = event.getPlayer();
        final UUID playerId = player.getPlayerId();

        // Check if the player is in the join cache
        final UUID targetId = playerJoinCache.getIfPresent(playerId);
        if (targetId == null) return;

        final Player targetPlayer = Bukkit.getPlayer(targetId);
        if (targetPlayer == null || !targetPlayer.isOnline()) return;

        final Location location = targetPlayer.getLocation().clone();
        player.getOnlinePlayer().teleportAsync(location);
    }
}