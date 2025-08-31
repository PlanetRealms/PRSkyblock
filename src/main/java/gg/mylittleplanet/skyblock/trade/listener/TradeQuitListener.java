package gg.mylittleplanet.skyblock.trade.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

@MLPListener
public class TradeQuitListener implements Listener {

    private final TradeManager tradeManager = MLPSkyblock.INSTANCE.getTradeManager();

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        final Player player = event.getPlayer();
        if (!this.tradeManager.has(player.getUniqueId())) return;

        final PlayerTrade trade = this.tradeManager.get(player.getUniqueId());

        this.tradeManager.cancelTrade(trade);
        trade.getItems().forEach(remoteItemStack ->
                player.getInventory().addItem(remoteItemStack.itemStack()).values()
                        .forEach(itemStack ->
                                // FIXME add to lost items instead
                                player.getWorld().dropItemNaturally(player.getLocation(), itemStack)
                        )
        );
    }
}
