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

@MLPRemoteListener(RemoteServerStopEvent.class)
public class RemoteServerStopListener implements SkyblockRemoteEventSubscriber<RemoteServerStopEvent> {
    private final TradeManager tradeManager = INSTANCE.getTradeManager();
    private final RemoteServerManager remoteServerManager = INSTANCE.getRemoteServerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void onEventInternal(@NotNull RemoteServerStopEvent event)  {
        this.handleTradeCancel(event);

        final String instance = event.getOriginServerId();

        this.remoteServerManager.remove(instance);
        this.remotePlanetManager.remove(instance);
    }

    private void handleTradeCancel(RemoteServerStopEvent event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                this.tradeManager.getTradeInstances().stream()
                        .filter(trade -> event.getOnlinePlayers().contains(trade.getInfo().playerId()))
                        .forEach(playerTrade -> {
                            final Trade trade = this.tradeManager.get(playerTrade.getParentTradeId());
                            for (Map.Entry<UUID, PlayerTrade> entry : trade.getTradeInstances().entrySet()) {
                                final Player player = Bukkit.getPlayer(entry.getKey());
                                final PlayerTrade localInstance = entry.getValue();

                                final UUID playerId = player.getUniqueId();

                                player.sendMessage(ColorUtils.color(
                                        MLPMessages.TRADE_CANCELLED.get(),
                                        Placeholder.parsed("player", trade.getOpposingInstance(playerId).getInfo().playerName())
                                ));
                                this.tradeManager.remove(trade.getTradeId());
                                player.closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                                this.tradeManager.givePlayerItems(player, localInstance.getItems(), localInstance.getMoneyOffer(),false);
                            }
                        })
        ));
    }
}
