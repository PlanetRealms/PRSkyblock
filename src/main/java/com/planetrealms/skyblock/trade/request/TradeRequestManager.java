package com.planetrealms.skyblock.trade.request;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.event.trade.UpstreamPlayerTradeStartEvent;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.trade.ProtocolPlayerTradeInfo;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.trade.PlayerTrade;
import com.planetrealms.skyblock.trade.Trade;
import com.planetrealms.skyblock.trade.TradeManager;
import com.planetrealms.skyblock.trade.config.TradeConfig;
import com.planetrealms.skyblock.trade.remote.event.ForwardPlayerTradeRequestAcceptEvent;
import com.planetrealms.skyblock.trade.remote.event.ForwardPlayerTradeRequestSendEvent;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.trade.remote.listener.ForwardPlayerTradeRequestAcceptListener.handleRequestAccept;

@NotNullByDefault
public class TradeRequestManager {
    private final Table<UUID, UUID, ProtocolPlayerTradeInfo> pendingRequests = HashBasedTable.create();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TradeManager tradeManager = INSTANCE.getTradeManager();

    public void addRequest(UUID target, ProtocolPlayerTradeInfo tradeInfo) {
        final Player player = Bukkit.getPlayer(target);
        if (player == null) return;

        final UUID tradePlayerId = tradeInfo.playerId();
        if (this.tradeManager.isTradeActive(target)) return;
        if (this.pendingRequests.contains(target, tradePlayerId)) return;

        player.sendMessage(ColorUtils.color(
                PRMessages.TRADE_REQUEST_RECEIVED.get(),
                Placeholder.parsed("player", tradeInfo.playerName())
        ));
        this.pendingRequests.put(target, tradePlayerId, tradeInfo);

        INSTANCE.getTaskScheduler().schedule(Tasks.later(
                INSTANCE,
                TradeConfig.TRADE_REQUEST_TIME.get() * 20L,
                _ -> this.pendingRequests.remove(target, tradePlayerId)
        ));
    }

    public @Nullable ProtocolPlayerTradeInfo getRequest(Player player, UUID uuid) {
        return this.pendingRequests.get(player.getUniqueId(), uuid);
    }

    public CompletableFuture<Boolean> createTradeRequest(Player player, UUID targetPlayerId) {
        final ProtocolPlayerTradeInfo info = this.createInfo(player);
        final String targetServer = this.playerManager.getServerByPlayerId(targetPlayerId);

        if (INSTANCE.getServerId().equals(targetServer)) {
            this.addRequest(targetPlayerId, info);
            return CompletableFuture.completedFuture(true);
        }

        if (targetServer != null) {
            final ForwardPlayerTradeRequestSendEvent event = new ForwardPlayerTradeRequestSendEvent(targetPlayerId, info);
            return INSTANCE.getRemoteEventBus().postToServerAndWaitForResponse(event, targetServer);
        }

        return CompletableFuture.completedFuture(false);
    }

    public CompletableFuture<Boolean> acceptTradeRequest(
            Player player,
            ProtocolPlayerTradeInfo sourceInfo
    ) {
        this.pendingRequests.remove(player.getUniqueId(), sourceInfo.playerId());
        final ProtocolPlayerTradeInfo targetInfo = this.createInfo(player);

        return INSTANCE.getProxyEventBus()
                .postToUpstreamAndWaitForResponse(new UpstreamPlayerTradeStartEvent(Set.of(sourceInfo, targetInfo)))
                .thenCompose(tradeId -> {
                    final CompletableFuture<Boolean> future = new CompletableFuture<>();

                    INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
                        try {
                            final PlayerTrade localTradeInstance = new PlayerTrade(tradeId, targetInfo);
                            final PlayerTrade remoteTradeInstance = new PlayerTrade(tradeId, sourceInfo);

                            final Map<UUID, PlayerTrade> instances = new HashMap<>();
                            instances.put(targetInfo.playerId(), localTradeInstance);
                            instances.put(sourceInfo.playerId(), remoteTradeInstance);

                            final Trade trade = new Trade(tradeId, instances);
                            this.tradeManager.add(tradeId, trade);
                            handleRequestAccept(trade);

                            if (sourceInfo.playerServer().equals(INSTANCE.getServerId())) {
                                future.complete(true);
                                return;
                            }

                            final ForwardPlayerTradeRequestAcceptEvent event = new ForwardPlayerTradeRequestAcceptEvent(trade);

                            INSTANCE.getRemoteEventBus()
                                    .postToServerAndWaitForResponse(event, sourceInfo.playerServer())
                                    .whenComplete((response, ex) -> {
                                        if (ex != null) {
                                            future.completeExceptionally(ex);
                                        } else {
                                            future.complete(response);
                                        }
                                    });
                        } catch (Exception ex) {
                            future.completeExceptionally(ex);
                        }
                    }));

                    return future;
                })
                .exceptionally(ex -> {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLAYER_TRADE,
                            player,
                            String.format(
                                    "Failed to accept trade request from %s to %s",
                                    sourceInfo.playerName(),
                                    targetInfo.playerName()
                            ),
                            ex
                    );
                    return false;
                });
    }

    private ProtocolPlayerTradeInfo createInfo(Player player) {
        return new ProtocolPlayerTradeInfo(player.getUniqueId(), player.getName(), INSTANCE.getServerId());
    }
}
