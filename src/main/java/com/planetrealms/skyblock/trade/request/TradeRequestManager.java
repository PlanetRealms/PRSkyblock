package com.planetrealms.skyblock.trade.request;

import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.communication.trade.PlayerTradeStartRequest;
import com.planetrealms.protocol.communication.trade.PlayerTradeCancelRequest;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.trade.ProtocolPlayerTradeInfo;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.trade.PlayerTrade;
import com.planetrealms.skyblock.trade.Trade;
import com.planetrealms.skyblock.trade.TradeManager;
import com.planetrealms.skyblock.trade.config.TradeConfig;
import com.planetrealms.skyblock.trade.remote.communication.TradeInviteAcceptRequest;
import com.planetrealms.skyblock.trade.remote.communication.TradeInviteSendRequest;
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
import static com.planetrealms.skyblock.trade.remote.listener.TradeInviteAcceptRequestHandler.handleRequestAccept;

@NotNullByDefault
public class TradeRequestManager {
    private final BackendRequestExecutor requestExecutor = INSTANCE.getBackendRequestExecutor();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final Table<UUID, UUID, ProtocolPlayerTradeInfo> pendingRequests = HashBasedTable.create();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TradeManager tradeManager = INSTANCE.getTradeManager();

    public boolean addRequest(UUID target, ProtocolPlayerTradeInfo tradeInfo) {
        final Player player = Bukkit.getPlayer(target);
        if (player == null || this.tradeManager.isTradeActive(target))
            return false;

        final UUID tradePlayerId = tradeInfo.playerId();
        if (this.pendingRequests.contains(target, tradePlayerId))
            return false;

        player.sendMessage(ColorUtils.color(
                PRMessages.TRADE_REQUEST_RECEIVED.get(),
                Placeholder.parsed("player", tradeInfo.playerName())
        ));
        this.pendingRequests.put(target, tradePlayerId, tradeInfo);

        taskScheduler.schedule(Tasks.later(
                INSTANCE,
                TradeConfig.TRADE_REQUEST_TIME.get() * 20L,
                _ -> this.pendingRequests.remove(target, tradePlayerId)
        ));
        return true;
    }

    public @Nullable ProtocolPlayerTradeInfo getRequest(Player player, UUID uuid) {
        return this.pendingRequests.get(player.getUniqueId(), uuid);
    }

    public CompletableFuture<Boolean> createTradeRequest(Player player, UUID targetPlayerId) {
        final ProtocolPlayerTradeInfo info = this.createInfo(player);
        final String targetServer = this.playerManager.getServerByPlayerId(targetPlayerId);

        if (INSTANCE.getServerId().equals(targetServer)) {
            return CompletableFuture.completedFuture(this.addRequest(targetPlayerId, info));
        }

        if (targetServer != null) {
            final TradeInviteSendRequest event = new TradeInviteSendRequest(targetPlayerId, info);
            return requestExecutor.forward(targetServer, event);
        }

        return CompletableFuture.completedFuture(false);
    }

    public CompletableFuture<Boolean> acceptTradeRequest(Player player, ProtocolPlayerTradeInfo sourceInfo) {
        this.pendingRequests.remove(player.getUniqueId(), sourceInfo.playerId());
        final ProtocolPlayerTradeInfo targetInfo = this.createInfo(player);

        return INSTANCE.getBackendRequestExecutor()
                .requestProxy(new PlayerTradeStartRequest(Set.of(sourceInfo, targetInfo)))
                .thenCompose(tradeId -> {
                    if (tradeId == null)
                        return CompletableFuture.completedFuture(false);

                    final CompletableFuture<Boolean> initialized = new CompletableFuture<>();
                    taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
                        try {
                            if (!player.isOnline() || this.tradeManager.isTradeActive(player.getUniqueId())) {
                                initialized.complete(false);
                                return;
                            }

                            final PlayerTrade local = new PlayerTrade(tradeId, targetInfo);
                            final PlayerTrade remote = new PlayerTrade(tradeId, sourceInfo);
                            final Map<UUID, PlayerTrade> instances = new HashMap<>();
                            instances.put(targetInfo.playerId(), local);
                            instances.put(sourceInfo.playerId(), remote);

                            final Trade trade = new Trade(tradeId, instances);
                            if (!this.tradeManager.add(tradeId, trade)) {
                                initialized.complete(false);
                                return;
                            }

                            handleRequestAccept(trade);
                            if (sourceInfo.playerServer().equals(INSTANCE.getServerId())) {
                                initialized.complete(Bukkit.getPlayer(sourceInfo.playerId()) != null);
                                return;
                            }

                            INSTANCE.getBackendRequestExecutor()
                                    .forward(sourceInfo.playerServer(), new TradeInviteAcceptRequest(trade))
                                    .whenComplete((response, ex) -> {
                                        if (ex != null)
                                            DEBUG_LOGGER.error(
                                                DebugSourceImpl.PLAYER_TRADE,
                                                "Failed to initialize remote trade " + tradeId,
                                                ex
                                            );
                                        initialized.complete(ex == null && Boolean.TRUE.equals(response));
                                    });
                        } catch (Exception ex) {
                            DEBUG_LOGGER.error(
                                DebugSourceImpl.PLAYER_TRADE,
                                "Failed to initialize trade " + tradeId,
                                ex
                            );
                            initialized.complete(false);
                        }
                    }));

                    return initialized.thenCompose(success -> {
                        if (success)
                            return CompletableFuture.completedFuture(true);

                        // Proxy session was created; release it if either backend could not initialize.
                        return INSTANCE.getBackendRequestExecutor()
                                .requestProxy(
                                        new PlayerTradeCancelRequest(tradeId, targetInfo.playerId()))
                                .handle((cancelled, ex) -> {
                                    if (ex != null)
                                        DEBUG_LOGGER.error(
                                            DebugSourceImpl.PLAYER_TRADE,
                                            "Failed to abort incomplete trade " + tradeId,
                                            ex
                                        );
                                    taskScheduler.schedule(Tasks.sync(INSTANCE, _ ->
                                            this.tradeManager.finishCancelled(tradeId)));
                                    return false;
                                });
                    });
                })
                .exceptionally(ex -> {
                    DEBUG_LOGGER.error(
                        DebugSourceImpl.PLAYER_TRADE,
                        player,
                        "Failed to accept trade request from " + sourceInfo.playerName() +
                                    " to " + targetInfo.playerName(),
                        ex
                    );
                    return false;
                });
    }

    private ProtocolPlayerTradeInfo createInfo(Player player) {
        return new ProtocolPlayerTradeInfo(player.getUniqueId(), player.getName(), INSTANCE.getServerId());
    }
}
