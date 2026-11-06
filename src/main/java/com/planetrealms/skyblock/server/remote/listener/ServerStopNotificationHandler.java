package com.planetrealms.skyblock.server.remote.listener;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.server.remote.RemoteServerManager;
import com.planetrealms.skyblock.server.remote.communication.ServerStopNotification;
import com.planetrealms.skyblock.trade.Trade;
import com.planetrealms.skyblock.trade.TradeManager;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(ServerStopNotification.class)
public class ServerStopNotificationHandler implements NotificationHandler<ServerStopNotification> {
    private final TradeManager tradeManager = INSTANCE.getTradeManager();
    private final RemoteServerManager remoteServerManager = INSTANCE.getRemoteServerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void handle(@NotNull ServerStopNotification event)  {
        this.handleRemoteTradeCancel(event);

        final String instance = event.getOriginInstanceId();

        this.remoteServerManager.remove(instance);
        this.remotePlanetManager.remove(instance);
    }

    private void handleRemoteTradeCancel(ServerStopNotification event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
            final Set<UUID> cancelledTrades = new HashSet<>();
            this.tradeManager.getTradeInstances().stream()
                    .filter(instance -> event.getOnlinePlayers().contains(instance.getInfo().playerId()))
                    .filter(instance -> cancelledTrades.add(instance.getParentTradeId()))
                    .forEach(instance -> {
                        final Trade trade = this.tradeManager.get(instance.getParentTradeId());
                        if (trade == null)
                            return;

                        this.tradeManager.cancelTrade(trade, instance.getInfo().playerId())
                                .thenAccept(cancelled -> {
                                    if (!cancelled)
                                        DEBUG_LOGGER.error(
                                                DebugSourceImpl.PLAYER_TRADE,
                                                "Could not cancel trade " + trade.getTradeId()
                                                        + " after server " + event.getOriginInstanceId() + " stopped"
                                        );
                                });
                    });
        }));
    }
}
