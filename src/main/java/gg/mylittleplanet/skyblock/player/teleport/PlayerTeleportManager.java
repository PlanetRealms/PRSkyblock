package gg.mylittleplanet.skyblock.player.teleport;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.UUID;

// handle requests
// store last location before accepting a teleport
@RequiredArgsConstructor
public class PlayerTeleportManager {
    private final MLPPlayerManager playerManager;
    // <targetId, <senderId, expiryTimestamp>>
    // FIXME need to run some expiry task
    private final Cache<UUID, Map<UUID, Long>> pendingTPRequests = CacheBuilder.newBuilder()
            .build();

    public boolean hasTPRequest(@NotNull UUID targetId, @NotNull UUID senderId) {
        final Map<UUID, Long> requests = pendingTPRequests.getIfPresent(targetId);
        if (requests == null) return false;
        final Long expiry = requests.get(senderId);
        if (expiry == null) return false;
        if (expiry < System.currentTimeMillis()) {
            requests.remove(senderId);
            pendingTPRequests.put(targetId, requests);
            return false;
        }
        return true;
    }

    public boolean sendTPRequest(@NotNull Player sender, @NotNull UUID targetId) {
        if (!playerManager.isOnline(targetId)) return false;

        if (Bukkit.getPlayer(targetId) != null) {
            final Player target = Bukkit.getPlayer(targetId);
            final MLPPlayer targetPlayer = playerManager.getFromCache(targetId);
            if (!targetPlayer.isTpaEnabled()) return false;

            // FIXME will need to send event to all servers but handle it here
            return true;
        }

        final String targetServer = playerManager.getServerByPlayerId(targetId);

        // FIXME will need to send event to all servers and handle it on the target server

        return true;
    }
}
