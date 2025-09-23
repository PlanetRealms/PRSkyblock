package gg.mylittleplanet.skyblock.player.teleport;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

// handle requests
// store last location before accepting a teleport
@RequiredArgsConstructor
public class PlayerTeleportManager {
    private final MLPPlayerManager playerManager;

    public boolean sendTPRequest(@NotNull Player sender, @NotNull String targetName) {
        final UUID targetId = playerManager.getPlayerIdByName(targetName);
        if (targetId == null) return false;
        if (!playerManager.isOnline(targetId)) return false;

        final String targetServer = playerManager.getServerByPlayerId(targetId);
        if (targetServer == null || targetServer.equals(MLPSkyblock.INSTANCE.getServerId())) {
            // FIXME will need to send event to all servers but handle it here
            return true;
        }

        // FIXME will need to send event to all servers and handle it on the target server

        return true;
    }
}
