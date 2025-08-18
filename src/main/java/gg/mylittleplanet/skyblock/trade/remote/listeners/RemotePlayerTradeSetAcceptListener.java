package gg.mylittleplanet.skyblock.trade.remote.listeners;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.guis.PlayerTradeGUI;
import gg.mylittleplanet.skyblock.trade.remote.events.RemotePlayerTradeSetAcceptEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(eventType = RemotePlayerTradeSetAcceptEvent.class)
public class RemotePlayerTradeSetAcceptListener implements EventSubscriber<RemotePlayerTradeSetAcceptEvent> {

    private final TradeManager tradeManager = MLPSkyblock.INSTANCE.getTradeManager();

    @Override
    public void onEvent(@NotNull RemotePlayerTradeSetAcceptEvent event) throws Throwable {
        MLPSkyblock.INSTANCE.getTaskScheduler().schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx -> {
            final PlayerTrade trade = this.tradeManager.get(event.getTargetPlayerId());
            if (trade == null) return;

            final PlayerTradeGUI gui = trade.getInventory();
            if (gui == null) return;

            gui.setRemoteAccept(event.isAccepted());
        }));
    }
}
