package gg.mylittleplanet.skyblock.server.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.server.remote.event.RemoteServerStopEvent;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(eventType = RemoteServerStopEvent.class)
public class RemoteServerStopListener implements EventSubscriber<RemoteServerStopEvent> {

    private final TradeManager tradeManager = MLPSkyblock.INSTANCE.getTradeManager();

    @Override
    public void onEvent(@NotNull RemoteServerStopEvent event) throws Throwable {
        MLPSkyblock.INSTANCE.getTaskScheduler().schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx ->
                this.tradeManager.getValues().stream()
                        .filter(trade -> event.getOnlinePlayers().contains(trade.getTargetInfo().playerId()))
                        .forEach(trade -> {
                            final Player player = trade.getPlayer();

                            player.sendMessage(ColorUtils.color(MLPMessages.TRADE_CANCELLED.getValue()));
                            this.tradeManager.remove(player.getUniqueId());
                            player.closeInventory();

                            trade.getItems().forEach(remoteItemStack ->
                                    player.getInventory().addItem(remoteItemStack.itemStack()).values()
                                            .forEach(itemStack -> player.getWorld().dropItemNaturally(
                                                    player.getLocation(),
                                                    itemStack)
                                            ));
                        })
        ));
    }
}
