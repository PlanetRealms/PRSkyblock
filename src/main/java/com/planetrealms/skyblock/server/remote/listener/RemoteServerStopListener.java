package com.planetrealms.skyblock.server.remote.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.server.remote.RemoteServerManager;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import com.planetrealms.skyblock.server.remote.event.RemoteServerStopEvent;
import com.planetrealms.skyblock.trade.Trade;
import com.planetrealms.skyblock.trade.TradeManager;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.trade.remote.listener.RemotePlayerTradeCancelListener.handleTradeCancel;

@PRRemoteListener(RemoteServerStopEvent.class)
public class RemoteServerStopListener implements SkyblockRemoteEventSubscriber<RemoteServerStopEvent> {
    private final TradeManager tradeManager = INSTANCE.getTradeManager();
    private final RemoteServerManager remoteServerManager = INSTANCE.getRemoteServerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void onEventInternal(@NotNull RemoteServerStopEvent event)  {
        this.handleRemoteTradeCancel(event);

        final String instance = event.getOriginServerId();

        this.remoteServerManager.remove(instance);
        this.remotePlanetManager.remove(instance);
    }

    private void handleRemoteTradeCancel(RemoteServerStopEvent event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                this.tradeManager.getTradeInstances().stream()
                        .filter(trade -> event.getOnlinePlayers().contains(trade.getInfo().playerId()))
                        .forEach(playerTrade -> {
                            final Trade trade = this.tradeManager.get(playerTrade.getParentTradeId());
                            handleTradeCancel(trade.getTradeId(), playerTrade.getInfo().playerId());
                        })
        ));
    }
}
