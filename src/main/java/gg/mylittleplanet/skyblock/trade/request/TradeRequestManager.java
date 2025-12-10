package gg.mylittleplanet.skyblock.trade.request;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.config.TradeConfig;
import gg.mylittleplanet.skyblock.trade.gui.PlayerTradeGUI;
import gg.mylittleplanet.skyblock.trade.remote.PlayerTradeInfo;
import gg.mylittleplanet.skyblock.trade.remote.event.RemotePlayerTradeRequestAcceptEvent;
import gg.mylittleplanet.skyblock.trade.remote.event.RemotePlayerTradeRequestSendEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class TradeRequestManager {
    private final Table<UUID, UUID, PlayerTradeInfo> pendingRequests = HashBasedTable.create();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TradeManager tradeManager = INSTANCE.getTradeManager();

    /**
     * Add a request to the cache.
     * @param target Target player ID
     * @param tradeInfo Trade info
     * @implNote Internal method!
     */
    public void addRequest(@NotNull UUID target, @NotNull PlayerTradeInfo tradeInfo) {
        final Player player = Bukkit.getPlayer(target);
        if (player == null) return;

        final UUID tradePlayerId = tradeInfo.playerId();
        if (this.tradeManager.has(target)) return;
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

    /**
     * Get trade info from a request.
     * @param player Player to check
     * @param uuid Target player ID
     * @return Trade info, if it exists
     */
    public @Nullable PlayerTradeInfo getRequest(@NotNull Player player, @NotNull UUID uuid) {
        return this.pendingRequests.get(player.getUniqueId(), uuid);
    }

    /**
     * Create a trade request.
     * @param player Source player
     * @param targetPlayerId Target player
     * @return Whether it was successful in sending the request
     */
    public boolean createTradeRequest(@NotNull Player player, @NotNull UUID targetPlayerId) {
        final RemotePlayerTradeRequestSendEvent event = new RemotePlayerTradeRequestSendEvent(
                PlayerTradeInfo.of(player),
                targetPlayerId
        );

        final String targetServer = this.playerManager.getServerByPlayerId(targetPlayerId);

        if (INSTANCE.getServerId().equals(targetServer)) {
            INSTANCE.getLocalEventBus().post(event);
            return true;
        } else if (targetServer != null) {
            INSTANCE.getRemoteEventBus().postToServer(event, targetServer);
            return true;
        }

        return false;
    }

    /**
     * Accept a trade request.
     * @param player Source player
     * @param sourceInfo Trade info
     */
    public void acceptTradeRequest(@NotNull Player player, @NotNull PlayerTradeInfo sourceInfo) {
        final PlayerTrade sourceTrade = new PlayerTrade(player, sourceInfo);
        this.tradeManager.add(player.getUniqueId(), sourceTrade);
        this.pendingRequests.remove(player.getUniqueId(), sourceInfo.playerId());

        final PlayerTradeGUI inventory = new PlayerTradeGUI(player, sourceTrade);
        sourceTrade.setInventory(inventory);
        inventory.show(player);

        final RemotePlayerTradeRequestAcceptEvent event = new RemotePlayerTradeRequestAcceptEvent(
                sourceInfo.playerId(),
                PlayerTradeInfo.of(player)
        );
        if (sourceInfo.playerServer().equals(INSTANCE.getServerId()))
            INSTANCE.getLocalEventBus().post(event);
        else
            INSTANCE.getRemoteEventBus().postToServer(event, sourceInfo.playerServer());
    }

}
