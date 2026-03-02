package gg.mylittleplanet.skyblock.trade.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.Trade;
import gg.mylittleplanet.skyblock.trade.TradeManager;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

@MLPListener
public class TradeQuitListener implements Listener {
    private final TradeManager tradeManager = MLPSkyblock.INSTANCE.getTradeManager();

    @EventHandler(ignoreCancelled = true)
    public void onQuit(PlayerQuitEvent event) {
        final Player player = event.getPlayer();
        if (Bukkit.isStopping()) return;
        if (!this.tradeManager.isTradeActive(player.getUniqueId())) return;

        final PlayerTrade playerTrade = this.tradeManager.getTradeInstance(player);
        final Trade trade = this.tradeManager.get(playerTrade.getParentTradeId());

        this.tradeManager.cancelTrade(trade, player.getUniqueId());
        this.tradeManager.givePlayerItems(player, playerTrade.getItems(), playerTrade.getMoneyOffer(), false);
    }
}
