package gg.mylittleplanet.skyblock.trade.remote.listeners;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.guis.PlayerTradeGUI;
import gg.mylittleplanet.skyblock.trade.remote.events.RemotePlayerTradeRequestAcceptEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(eventType = RemotePlayerTradeRequestAcceptEvent.class)
public class RemotePlayerTradeRequestAcceptListener implements EventSubscriber<RemotePlayerTradeRequestAcceptEvent> {

    private final TradeManager tradeManager = MLPSkyblock.INSTANCE.getTradeManager();

    @Override
    public void onEvent(@NotNull RemotePlayerTradeRequestAcceptEvent event) throws Throwable {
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
