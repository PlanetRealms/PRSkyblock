package gg.mylittleplanet.skyblock.player.remote;

import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTeleportToPlayerEvent;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTeleportEvent;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@RequiredArgsConstructor
public class RemotePlayerManager {

    public void teleportToRemoteLocation(@NotNull String targetServer, @NotNull Player player, @NotNull LocationData locationData) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.postToServer(new RemotePlayerTeleportEvent(player.getUniqueId(), locationData), targetServer);
        INSTANCE.getPluginMessagingChannel().sendToServer(player, targetServer);
    }

    public void teleportToRemotePlayer(@NotNull String targetServer, @NotNull Player player, @NotNull UUID targetId) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.postToServer(new RemotePlayerTeleportToPlayerEvent(player.getUniqueId(), targetId), targetServer);
        INSTANCE.getPluginMessagingChannel().sendToServer(player, targetServer);
    }
}
