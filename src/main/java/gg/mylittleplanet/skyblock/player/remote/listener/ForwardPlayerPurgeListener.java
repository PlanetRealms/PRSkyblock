package gg.mylittleplanet.skyblock.player.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.event.ForwardPlayerPurgeEvent;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(ForwardPlayerPurgeEvent.class)
public class ForwardPlayerPurgeListener implements EventSubscriber<ForwardPlayerPurgeEvent> {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    @Override
    public void onEvent(@NotNull ForwardPlayerPurgeEvent event) {
        final MLPPlayer player = playerManager.getFromCache(event.getPlayerId());
        if (player == null) return;
        playerManager.purgePlayer(player);
    }
}