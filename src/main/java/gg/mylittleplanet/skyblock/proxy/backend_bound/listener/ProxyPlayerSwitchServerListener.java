package gg.mylittleplanet.skyblock.proxy.backend_bound.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerQuitEvent;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerForwardEvent;
import gg.mylittleplanet.skyblock.proxy.backend_bound.event.ProxyPlayerSwitchServerEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(ProxyPlayerSwitchServerEvent.class)
public class ProxyPlayerSwitchServerListener implements EventSubscriber<ProxyPlayerSwitchServerEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEvent(@NotNull ProxyPlayerSwitchServerEvent event) {
        final UUID playerId = event.getPlayerId();

        this.playerManager.removeOnlinePlayer(event.getPreviousServer(), playerId);

        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(playerId);
        if (mlpPlayer == null) return;

        this.playerManager.removeFromCache(playerId);
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                new MLPPlayerQuitEvent(mlpPlayer, true).callEvent()
        ));

        INSTANCE.getProxyEventBus().postToServer(new RemotePlayerForwardEvent(playerId, mlpPlayer), event.getTargetServer());

        this.playerManager.saveValue(mlpPlayer);
    }
}
