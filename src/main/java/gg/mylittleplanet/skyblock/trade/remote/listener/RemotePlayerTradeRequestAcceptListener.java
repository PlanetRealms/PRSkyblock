package gg.mylittleplanet.skyblock.trade.remote.listener;

import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.Trade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.gui.PlayerTradeGUI;
import gg.mylittleplanet.skyblock.trade.remote.event.RemotePlayerTradeRequestAcceptEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlayerTradeRequestAcceptEvent.class)
public class RemotePlayerTradeRequestAcceptListener
        implements SkyblockRemoteEventSubscriber<RemotePlayerTradeRequestAcceptEvent> {
    private static final TradeManager TRADE_MANAGER = INSTANCE.getTradeManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerTradeRequestAcceptEvent event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final Trade trade = event.getTrade();
            System.out.println("Received trade request accept - UUID: " + trade.getTradeId());
            TRADE_MANAGER.add(trade.getTradeId(), trade);
            handleRequestAccept(trade);
        }));
    }

    public static void handleRequestAccept(@NotNull Trade trade) {
        for (Map.Entry<@NotNull UUID, @NotNull PlayerTrade> entry : trade.getTradeInstances().entrySet()) {
            final UUID playerId = entry.getKey();
            final Player player = Bukkit.getPlayer(playerId);
            if (player == null)
                continue;

            final PlayerTrade instance = entry.getValue();
            final PlayerTradeGUI inventory = new PlayerTradeGUI(player, instance);
            instance.setTradeInventory(inventory);
            inventory.show(player);
        }
    }
}
