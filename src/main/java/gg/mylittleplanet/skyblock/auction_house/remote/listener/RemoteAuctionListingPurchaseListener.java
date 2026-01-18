package gg.mylittleplanet.skyblock.auction_house.remote.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.auction_house.history.AuctionHistoryItem;
import gg.mylittleplanet.skyblock.auction_house.remote.event.RemoteAuctionListingPurchaseEvent;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemoteAuctionListingPurchaseEvent.class)
public class RemoteAuctionListingPurchaseListener implements SkyblockRemoteEventSubscriber<RemoteAuctionListingPurchaseEvent> {

    @Override
    public void onEventInternal(@NotNull RemoteAuctionListingPurchaseEvent event) {
        final AuctionHistoryItem item = event.getItem();
        INSTANCE.getAuctionHouseManager().removeFromCache(item.getAuctionId());
        INSTANCE.getAuctionHistoryManager().addToCache(item);
        final Player seller = Bukkit.getPlayer(item.getSellerId());

        if (seller != null) {
            // FIXME does it have deferred message if not online at the time of sale? And any other auction actions?
            final Component message = ColorUtils.color(MLPMessages.AUCTION_ITEM_SOLD.get(),
                    Placeholder.parsed("player", item.getBuyerName()),
                    Placeholder.parsed("price", event.getItem().getFormattedPrice()));

            seller.sendMessage(message);

            INSTANCE.getSounds().get("auction-item-sold").play(seller);
        }
    }
}
