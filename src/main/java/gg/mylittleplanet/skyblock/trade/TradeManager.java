package gg.mylittleplanet.skyblock.trade;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.trade.remote.PlayerTradeInfo;
import gg.mylittleplanet.skyblock.trade.remote.RemoteItemStack;
import gg.mylittleplanet.skyblock.trade.remote.event.*;
import gg.mylittleplanet.toolkit.data.DataMapManager;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

// Player -> Trade Map
public class TradeManager extends DataMapManager<UUID, PlayerTrade> {

    public void addItem(@NotNull PlayerTrade trade, @NotNull RemoteItemStack itemStack) {
        final PlayerTradeInfo info = trade.getTargetInfo();

        final RemotePlayerTradeItemAddEvent event = new RemotePlayerTradeItemAddEvent(info.playerId(), itemStack);
        if (info.playerServer().equals(MLPSkyblock.INSTANCE.getServerId()))
            MLPSkyblock.INSTANCE.getLocalEventBus().post(event);
        else
            MLPSkyblock.INSTANCE.getRemoteEventBus().postToServer(event, info.playerServer());
    }

    public void removeItem(@NotNull PlayerTrade trade, @NotNull RemoteItemStack itemStack) {
        final PlayerTradeInfo info = trade.getTargetInfo();

        final RemotePlayerTradeItemRemoveEvent event = new RemotePlayerTradeItemRemoveEvent(info.playerId(), itemStack.uniqueId());
        if (info.playerServer().equals(MLPSkyblock.INSTANCE.getServerId()))
            MLPSkyblock.INSTANCE.getLocalEventBus().post(event);
        else
            MLPSkyblock.INSTANCE.getRemoteEventBus().postToServer(event, info.playerServer());
    }

    public void setAccepted(@NotNull PlayerTrade trade) {
        final PlayerTradeInfo info = trade.getTargetInfo();

        final RemotePlayerTradeSetAcceptEvent event = new RemotePlayerTradeSetAcceptEvent(info.playerId(), trade.isLocalAccept());
        if (info.playerServer().equals(MLPSkyblock.INSTANCE.getServerId()))
            MLPSkyblock.INSTANCE.getLocalEventBus().post(event);
        else
            MLPSkyblock.INSTANCE.getRemoteEventBus().postToServer(event, info.playerServer());
    }

    public void tradeSuccess(@NotNull PlayerTrade trade) {
        final PlayerTradeInfo info = trade.getTargetInfo();

        final RemotePlayerTradeSuccessEvent event = new RemotePlayerTradeSuccessEvent(info.playerId());
        if (info.playerServer().equals(MLPSkyblock.INSTANCE.getServerId()))
            MLPSkyblock.INSTANCE.getLocalEventBus().post(event);
        else
            MLPSkyblock.INSTANCE.getRemoteEventBus().postToServer(event, info.playerServer());
    }

    public void cancelTrade(@NotNull PlayerTrade trade) {
        this.remove(trade.getPlayer().getUniqueId());
        final PlayerTradeInfo info = trade.getTargetInfo();

        final RemotePlayerTradeCancelEvent event = new RemotePlayerTradeCancelEvent(info.playerId());
        if (info.playerServer().equals(MLPSkyblock.INSTANCE.getServerId()))
            MLPSkyblock.INSTANCE.getLocalEventBus().post(event);
        else
            MLPSkyblock.INSTANCE.getRemoteEventBus().postToServer(event, info.playerServer());
    }

    public void shutdown() {
        this.getValues()
                .forEach(trade -> {
                    final Player player = trade.getPlayer();
                    trade.getItems().forEach(remoteItemStack -> player.getInventory().addItem(remoteItemStack.itemStack()).values()
                            // FIXME add to lost items instead
                            .forEach(itemStack -> player.getWorld().dropItemNaturally(player.getLocation(), itemStack)));
                });
    }
}
