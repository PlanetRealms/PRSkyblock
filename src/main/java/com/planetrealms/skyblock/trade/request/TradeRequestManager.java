package com.planetrealms.skyblock.trade.request;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.event.trade.UpstreamPlayerTradeStartEvent;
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
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.trade.remote.listener.ForwardPlayerTradeRequestAcceptListener.handleRequestAccept;

public class TradeRequestManager {
    private final Table<UUID, UUID, ProtocolPlayerTradeInfo> pendingRequests = HashBasedTable.create();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TradeManager tradeManager = INSTANCE.getTradeManager();

    public void addRequest(@NotNull UUID target, @NotNull ProtocolPlayerTradeInfo tradeInfo) {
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
                ctx -> this.pendingRequests.remove(target, tradePlayerId)
        ));
    }

    public @Nullable ProtocolPlayerTradeInfo getRequest(@NotNull Player player, @NotNull UUID uuid) {
        return this.pendingRequests.get(player.getUniqueId(), uuid);
    }

    public boolean createTradeRequest(@NotNull Player player, @NotNull UUID targetPlayerId) {
        final ProtocolPlayerTradeInfo info = this.createInfo(player);
        final String targetServer = this.playerManager.getServerByPlayerId(targetPlayerId);

        if (INSTANCE.getServerId().equals(targetServer)) {
            this.addRequest(targetPlayerId, info);
            return true;
        }

        if (targetServer != null) {
            final ForwardPlayerTradeRequestSendEvent event = new ForwardPlayerTradeRequestSendEvent(
                    info,
                    targetPlayerId
            );

            INSTANCE.getRemoteEventBus().postToServer(event, targetServer);
            return true;
        }

        return false;
    }

    public void acceptTradeRequest(@NotNull Player player, @NotNull ProtocolPlayerTradeInfo sourceInfo) {
        this.pendingRequests.remove(player.getUniqueId(), sourceInfo.playerId());
        final ProtocolPlayerTradeInfo targetInfo = this.createInfo(player);

        INSTANCE.getProxyEventBus().postToUpstreamAndWaitForResponse(new UpstreamPlayerTradeStartEvent(Set.of(sourceInfo, targetInfo)))
                .thenAccept(tradeId ->
                        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
                            final PlayerTrade localTradeInstance = new PlayerTrade(tradeId, targetInfo);
                            final PlayerTrade remoteTradeInstance = new PlayerTrade(tradeId, sourceInfo);

                            final Map<UUID, PlayerTrade> instances = new HashMap<>();
                            instances.put(targetInfo.playerId(), localTradeInstance);
                            instances.put(sourceInfo.playerId(), remoteTradeInstance);

                            final Trade trade = new Trade(tradeId, instances);
                            this.tradeManager.add(tradeId, trade);

                            handleRequestAccept(trade);
                            if (sourceInfo.playerServer().equals(INSTANCE.getServerId())) return;

                            final ForwardPlayerTradeRequestAcceptEvent event = new ForwardPlayerTradeRequestAcceptEvent(trade);
                            INSTANCE.getRemoteEventBus().postToServer(event, sourceInfo.playerServer());
                        })))
                .exceptionally(ex -> {
                    ex.printStackTrace();

                    return null;
                });
    }

    private @NotNull ProtocolPlayerTradeInfo createInfo(@NotNull Player player) {
        return new ProtocolPlayerTradeInfo(player.getUniqueId(), player.getName(), INSTANCE.getServerId());
    }
}
