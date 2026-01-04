package gg.mylittleplanet.skyblock.auction_house.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseItem;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.event.PlayerNetworkJoinEvent;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.List;

@MLPListener
public class CollectionBinRemindListener implements Listener {

    @EventHandler(ignoreCancelled = true)
    public void onCollectionBin(PlayerNetworkJoinEvent event) {
        final MLPPlayer mlpPlayer = event.getPlayer();
        final List<AuctionHouseItem> items = mlpPlayer.getExpiredAuctionItems();

        if (!items.isEmpty())
            mlpPlayer.getOnlinePlayer().sendMessage(ColorUtils.color(
                    MLPMessages.COLLECTION_BIN_REMINDER.get(),
                    Placeholder.parsed("items", items.size() + "")
            ));
    }
}
