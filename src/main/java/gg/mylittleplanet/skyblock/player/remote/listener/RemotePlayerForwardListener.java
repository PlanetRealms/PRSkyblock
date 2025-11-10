package gg.mylittleplanet.skyblock.player.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerForwardEvent;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerJoinEvent;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlayerForwardEvent.class)
public class RemotePlayerForwardListener implements EventSubscriber<RemotePlayerForwardEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEvent(@NotNull RemotePlayerForwardEvent event) {
        final MLPPlayer mlpPlayer = event.getPlayerData();
        final UUID playerId = event.getPlayerId();
        this.playerManager.add(playerId, mlpPlayer);

        final CompletableFuture<Player> future = new CompletableFuture<>();
        this.playerManager.getWaitingForPlayer().put(playerId, future);

        future.thenAccept(player -> {
            System.out.println("Forwarded join!");
            new MLPPlayerJoinEvent(mlpPlayer, false).callEvent(); // this is guaranteed to be false since it was a forwarded one

            URL url;
            try {
                url = URI.create(mlpPlayer.getSkinTexture()).toURL();
            } catch (MalformedURLException e) {
                INSTANCE.getLogger().log(Level.SEVERE, "Unable to read player skin URL", e);
                return;
            }

            INSTANCE.getRemoteEventBus().post(new RemotePlayerJoinEvent(
                    RemotePlayerData.of(mlpPlayer),
                    mlpPlayer.getPlayerName(),
                    url,
                    mlpPlayer.getPlayerName(),
                    false
            ));
        });
    }
}
