package gg.mylittleplanet.skyblock.trade.remote.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.gui.PlayerTradeGUI;
import gg.mylittleplanet.skyblock.trade.remote.event.RemotePlayerTradeSetAcceptEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(RemotePlayerTradeSetAcceptEvent.class)
public class RemotePlayerTradeSetAcceptListener implements SkyblockRemoteEventSubscriber<RemotePlayerTradeSetAcceptEvent> {

    private final TradeManager tradeManager = MLPSkyblock.INSTANCE.getTradeManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerTradeSetAcceptEvent event) {
        MLPSkyblock.INSTANCE.getTaskScheduler().schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx -> {
            final PlayerTrade trade = this.tradeManager.get(event.getTargetPlayerId());
            if (trade == null) return;

            final PlayerTradeGUI gui = trade.getInventory();
            if (gui == null) return;

            gui.setRemoteAccept(event.isAccepted());
        }));
    }
}
