package com.planetrealms.skyblock.trade.remote.listener;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.server.remote.ForwardRPCRequestSubscriber;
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
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(ForwardPlayerTradeRequestAcceptEvent.class)
public class ForwardPlayerTradeRequestAcceptListener
        implements ForwardRPCRequestSubscriber<ForwardPlayerTradeRequestAcceptEvent> {
    private static final TradeManager TRADE_MANAGER = INSTANCE.getTradeManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull ForwardPlayerTradeRequestAcceptEvent event) {
        final CompletableFuture<RPCResponse<?>> response = new CompletableFuture<>();
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
            try {
                final Trade trade = event.getTrade();
                final boolean hasLocalParticipant = trade.getTradeInstances().values().stream()
                        .anyMatch(participant -> participant.getInfo().playerServer().equals(INSTANCE.getServerId())
                                && Bukkit.getPlayer(participant.getInfo().playerId()) != null
                                && !TRADE_MANAGER.isTradeActive(participant.getInfo().playerId()));
                if (!hasLocalParticipant || !TRADE_MANAGER.add(trade.getTradeId(), trade)) {
                    response.complete(RPCResponse.forEvent(event, false));
                    return;
                }

                handleRequestAccept(trade);
                response.complete(RPCResponse.forEvent(event, true));
            } catch (Exception ex) {
                DEBUG_LOGGER.error(DebugSourceImpl.PLAYER_TRADE,
                        "Failed to accept forwarded trade request", ex);
                response.complete(RPCResponse.forEvent(event, false));
            }
        }));
        return response;
    }

    public static void handleRequestAccept(@NotNull Trade trade) {
        for (Map.Entry<@NotNull UUID, @NotNull PlayerTrade> entry : trade.getTradeInstances().entrySet()) {
            final Player player = Bukkit.getPlayer(entry.getKey());
            if (player == null)
                continue;

            final PlayerTradeGUI inventory = new PlayerTradeGUI(player, entry.getValue());
            entry.getValue().setTradeInventory(inventory);
            inventory.show(player);
        }
    }
}
