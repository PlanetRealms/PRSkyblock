package gg.mylittleplanet.skyblock.trade.remote.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.gui.PlayerTradeGUI;
import gg.mylittleplanet.skyblock.trade.remote.event.RemotePlayerTradeItemRemoveEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(RemotePlayerTradeItemRemoveEvent.class)
public class RemotePlayerTradeItemRemoveListener implements SkyblockRemoteEventSubscriber<RemotePlayerTradeItemRemoveEvent> {

    private final TradeManager tradeManager = MLPSkyblock.INSTANCE.getTradeManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerTradeItemRemoveEvent event) {
        MLPSkyblock.INSTANCE.getTaskScheduler().schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx -> {
            final PlayerTrade trade = this.tradeManager.get(event.getTargetId());
            if (trade == null) return;

            final PlayerTradeGUI gui = trade.getInventory();
            if (gui == null) return;

            gui.removeRemoteItem(event.getItemId());
        }));
    }
}
