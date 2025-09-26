package gg.mylittleplanet.skyblock.player.remote.listener.tp;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTPARequestEvent;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlayerTPARequestEvent.class)
public class RemotePlayerTPARequestListener implements EventSubscriber<RemotePlayerTPARequestEvent> {
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    @Override
    public void onEvent(@NotNull RemotePlayerTPARequestEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID targetId = event.getTargetId();

        teleportManager.addTPRequest(playerId, targetId);

        if (event.getTargetServer().equals(INSTANCE.getServerId())) {
            final Player target = Bukkit.getPlayer(targetId);
            teleportManager.notifyAboutRequestReceived(target, playerId);
        }
    }
}
