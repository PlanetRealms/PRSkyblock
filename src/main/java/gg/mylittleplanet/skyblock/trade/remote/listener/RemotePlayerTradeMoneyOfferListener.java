package gg.mylittleplanet.skyblock.trade.remote.listener;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.gui.PlayerTradeGUI;
import gg.mylittleplanet.skyblock.trade.remote.event.RemotePlayerTradeMoneyOfferEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME add remote event subscriber with debug logging like we do with protocol already
@MLPRemoteListener(RemotePlayerTradeMoneyOfferEvent.class)
public class RemotePlayerTradeMoneyOfferListener implements SkyblockRemoteEventSubscriber<RemotePlayerTradeMoneyOfferEvent> {

    private final TradeManager tradeManager = INSTANCE.getTradeManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerTradeMoneyOfferEvent event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final PlayerTrade trade = this.tradeManager.get(event.getTargetId());
            if (trade == null) return;

            final PlayerTradeGUI gui = trade.getInventory();
            if (gui == null) return;

            gui.modifyRemoteMoneyOffer(event.getMoneyOffer());
        }));
    }
}
