package gg.mylittleplanet.skyblock.trade.remote.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.gui.PlayerTradeGUI;
import gg.mylittleplanet.skyblock.trade.remote.event.RemotePlayerTradeRequestAcceptEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(RemotePlayerTradeRequestAcceptEvent.class)
public class RemotePlayerTradeRequestAcceptListener implements SkyblockRemoteEventSubscriber<RemotePlayerTradeRequestAcceptEvent> {

    private final TradeManager tradeManager = MLPSkyblock.INSTANCE.getTradeManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerTradeRequestAcceptEvent event) {
        MLPSkyblock.INSTANCE.getTaskScheduler().schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx -> {
            final Player player = Bukkit.getPlayer(event.getSourceId());
            if (player == null) return;

            final PlayerTrade trade = new PlayerTrade(player, event.getTradeInfo());

            final PlayerTradeGUI inventory = new PlayerTradeGUI(player, trade);
            trade.setInventory(inventory);
            inventory.show(player);

            this.tradeManager.add(event.getSourceId(), trade);
        }));
    }
}
