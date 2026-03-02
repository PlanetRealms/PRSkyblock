package gg.mylittleplanet.skyblock.server.remote.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerManager;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import gg.mylittleplanet.skyblock.server.remote.event.RemoteServerStopEvent;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.Trade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.trade.remote.listener.RemotePlayerTradeCancelListener.handleTradeCancel;

@MLPRemoteListener(RemoteServerStopEvent.class)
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
