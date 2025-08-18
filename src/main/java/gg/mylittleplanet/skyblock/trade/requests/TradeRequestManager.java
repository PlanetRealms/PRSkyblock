package gg.mylittleplanet.skyblock.trade.requests;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.config.TradeConfig;
import gg.mylittleplanet.skyblock.trade.guis.PlayerTradeGUI;
import gg.mylittleplanet.skyblock.trade.remote.PlayerTradeInfo;
import gg.mylittleplanet.skyblock.trade.remote.events.RemotePlayerTradeRequestAcceptEvent;
import gg.mylittleplanet.skyblock.trade.remote.events.RemotePlayerTradeRequestSendEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class TradeRequestManager {

    private final Table<UUID, UUID, PlayerTradeInfo> pendingRequests = HashBasedTable.create();
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();
    private final TradeManager tradeManager = MLPSkyblock.INSTANCE.getTradeManager();

    public void addRequest(@NotNull UUID target, @NotNull PlayerTradeInfo tradeInfo) {
        final Player player = Bukkit.getPlayer(target);
        if (player == null) return;

        final UUID tradePlayerId = tradeInfo.playerId();
        if (this.tradeManager.has(target)) return;
        if (this.pendingRequests.contains(target, tradePlayerId)) return;

        player.sendMessage(ColorUtils.color(MLPMessages.TRADE_REQUEST_RECEIVED.getValue(), Placeholder.parsed("player", tradeInfo.playerName())));
        this.pendingRequests.put(target, tradePlayerId, tradeInfo);

        MLPSkyblock.INSTANCE.getTaskScheduler().schedule(Tasks.later(MLPSkyblock.INSTANCE, TradeConfig.TRADE_REQUEST_TIME.getValue() * 20L, ctx ->
                this.pendingRequests.remove(target, tradePlayerId)));
    }

    public @Nullable PlayerTradeInfo getRequest(@NotNull Player player, @NotNull UUID uuid) {
        return this.pendingRequests.get(player.getUniqueId(), uuid);
    }

    public boolean createTradeRequest(@NotNull Player player, @NotNull UUID targetPlayerId) {
        final RemotePlayerTradeRequestSendEvent event = new RemotePlayerTradeRequestSendEvent(PlayerTradeInfo.of(player), targetPlayerId);

        if (Bukkit.getPlayer(targetPlayerId) == null) {
            final String targetServer = this.playerManager.getServerByPlayerId(targetPlayerId);
            if (targetServer == null) return false;

            MLPSkyblock.INSTANCE.getRemoteEventBus().postToServer(event, targetServer);
        } else
            MLPSkyblock.INSTANCE.getLocalEventBus().post(event);

        return true;
    }

    public void acceptTradeRequest(@NotNull Player player, @NotNull PlayerTradeInfo sourceInfo) {
        final PlayerTrade sourceTrade = new PlayerTrade(player, sourceInfo);
        this.tradeManager.add(player.getUniqueId(), sourceTrade);
        this.pendingRequests.remove(player.getUniqueId(), sourceInfo.playerId());

        final PlayerTradeGUI inventory = new PlayerTradeGUI(player, sourceTrade);
        sourceTrade.setInventory(inventory);
        inventory.show(player);

        final RemotePlayerTradeRequestAcceptEvent event = new RemotePlayerTradeRequestAcceptEvent(sourceInfo.playerId(), PlayerTradeInfo.of(player));
        if (sourceInfo.playerServer().equals(MLPSkyblock.INSTANCE.getServerId()))
            MLPSkyblock.INSTANCE.getLocalEventBus().post(event);
        else
            MLPSkyblock.INSTANCE.getRemoteEventBus().postToServer(event, sourceInfo.playerServer());
    }

}
