package gg.mylittleplanet.skyblock.trade;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.trade.guis.PlayerTradeGUI;
import gg.mylittleplanet.skyblock.trade.remote.PlayerTradeInfo;
import gg.mylittleplanet.skyblock.trade.remote.events.RemotePlayerTradeItemAddEvent;
import gg.mylittleplanet.skyblock.trade.remote.events.RemotePlayerTradeRequestAcceptEvent;
import gg.mylittleplanet.skyblock.trade.remote.events.RemotePlayerTradeRequestSendEvent;
import gg.mylittleplanet.toolkit.data.DataMapManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

// Player -> Trade Map
public class TradeManager extends DataMapManager<UUID, PlayerTrade> {

    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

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
        final PlayerTrade sourceTrade = new PlayerTrade(sourceInfo);
        this.add(player.getUniqueId(), sourceTrade);

        final PlayerTradeGUI inventory = new PlayerTradeGUI(player, sourceTrade);
        sourceTrade.setInventory(inventory);
        inventory.show(player);

        final PlayerTrade targetTrade = new PlayerTrade(PlayerTradeInfo.of(player));

        final RemotePlayerTradeRequestAcceptEvent event = new RemotePlayerTradeRequestAcceptEvent(sourceInfo.playerId(), targetTrade);
        if (sourceInfo.playerServer().equals(MLPSkyblock.INSTANCE.getServerId()))
            MLPSkyblock.INSTANCE.getLocalEventBus().post(event);
        else
            MLPSkyblock.INSTANCE.getRemoteEventBus().postToServer(event, sourceInfo.playerServer());
    }

    public void addItem(@NotNull PlayerTrade trade, @NotNull ItemStack itemStack) {
        final PlayerTradeInfo info = trade.getTargetInfo();

        final RemotePlayerTradeItemAddEvent event = new RemotePlayerTradeItemAddEvent(info.playerId(), itemStack);
        if (info.playerServer().equals(MLPSkyblock.INSTANCE.getServerId()))
            MLPSkyblock.INSTANCE.getLocalEventBus().post(event);
        else
            MLPSkyblock.INSTANCE.getRemoteEventBus().postToServer(event, info.playerServer());
    }
}
