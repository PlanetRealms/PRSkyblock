package gg.mylittleplanet.skyblock.player.remote.forwarded.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.remote.forwarded.ForwardedPlayerAction;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.Nullable;

@MLPListener
public class ForwardedPlayerActionListener implements Listener {

    @EventHandler
    public void onJoin(MLPPlayerJoinEvent event) {
        final MLPPlayer mlpPlayer = event.getPlayer();
        final @Nullable ForwardedPlayerAction forwardedPlayerAction = mlpPlayer.getForwardedPlayerAction();

        if (forwardedPlayerAction != null) {
            forwardedPlayerAction.handle(mlpPlayer);
            mlpPlayer.setForwardedPlayerAction(null);
        }
    }
}
