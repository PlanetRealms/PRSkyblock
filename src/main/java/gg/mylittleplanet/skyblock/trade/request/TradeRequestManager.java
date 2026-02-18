package gg.mylittleplanet.skyblock.trade.request;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.event.trade.UpstreamPlayerTradeStartEvent;
import gg.mylittleplanet.protocol.trade.ProtocolPlayerTradeInfo;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.Trade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.config.TradeConfig;
import gg.mylittleplanet.skyblock.trade.remote.event.RemotePlayerTradeRequestAcceptEvent;
import gg.mylittleplanet.skyblock.trade.remote.event.RemotePlayerTradeRequestSendEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.trade.remote.listener.RemotePlayerTradeRequestAcceptListener.handleRequestAccept;

public class TradeRequestManager {
    private final Table<UUID, UUID, ProtocolPlayerTradeInfo> pendingRequests = HashBasedTable.create();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TradeManager tradeManager = INSTANCE.getTradeManager();

    public void addRequest(@NotNull UUID target, @NotNull ProtocolPlayerTradeInfo tradeInfo) {
        final Player player = Bukkit.getPlayer(target);
        if (player == null) return;

        final UUID tradePlayerId = tradeInfo.playerId();
        if (this.tradeManager.isTradeActive(target)) return;
        if (this.pendingRequests.contains(target, tradePlayerId)) return;

        player.sendMessage(ColorUtils.color(
                MLPMessages.TRADE_REQUEST_RECEIVED.get(),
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
            final RemotePlayerTradeRequestSendEvent event = new RemotePlayerTradeRequestSendEvent(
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

        INSTANCE.getProxyEventBus().postToServerAndWaitForResponse(
                        new UpstreamPlayerTradeStartEvent(Set.of(sourceInfo, targetInfo)),
                        "proxy"
                )
                .thenAccept(tradeId -> {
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

                        final RemotePlayerTradeRequestAcceptEvent event = new RemotePlayerTradeRequestAcceptEvent(trade);
                        INSTANCE.getRemoteEventBus().postToServer(event, sourceInfo.playerServer());
                    }));
                })
                .exceptionally(ex -> {
                    ex.printStackTrace();

                    return null;
                });
    }

    private @NotNull ProtocolPlayerTradeInfo createInfo(@NotNull Player player) {
        return new ProtocolPlayerTradeInfo(player.getUniqueId(), player.getName(), INSTANCE.getServerId());
    }
}
