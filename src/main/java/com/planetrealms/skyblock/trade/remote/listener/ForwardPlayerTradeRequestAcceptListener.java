package com.planetrealms.skyblock.trade.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import com.planetrealms.skyblock.trade.PlayerTrade;
import com.planetrealms.skyblock.trade.Trade;
import com.planetrealms.skyblock.trade.TradeManager;
import com.planetrealms.skyblock.trade.gui.PlayerTradeGUI;
import com.planetrealms.skyblock.trade.remote.event.ForwardPlayerTradeRequestAcceptEvent;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(ForwardPlayerTradeRequestAcceptEvent.class)
public class ForwardPlayerTradeRequestAcceptListener
        implements SkyblockRemoteEventSubscriber<ForwardPlayerTradeRequestAcceptEvent> {
    private static final TradeManager TRADE_MANAGER = INSTANCE.getTradeManager();

    @Override
    public void onEventInternal(@NotNull ForwardPlayerTradeRequestAcceptEvent event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final Trade trade = event.getTrade();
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
