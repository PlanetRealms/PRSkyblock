package gg.mylittleplanet.skyblock.auction_house.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.auction_house.history.AuctionHistoryItem;
import gg.mylittleplanet.skyblock.auction_house.remote.event.RemoteAuctionListingPurchaseEvent;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(eventType = RemoteAuctionListingPurchaseEvent.class)
public class RemoteAuctionListingPurchaseListener implements EventSubscriber<RemoteAuctionListingPurchaseEvent> {

    @Override
    public void onEvent(@NotNull RemoteAuctionListingPurchaseEvent event) throws Throwable {
        final AuctionHistoryItem item = event.getItem();
        INSTANCE.getAuctionHouseManager().removeFromCache(item.getAuctionId());
        INSTANCE.getAuctionHistoryManager().addToCache(item);
        final Player seller = Bukkit.getPlayer(item.getSellerId());

        if (seller != null) {
            final Component message = ColorUtils.color(MLPMessages.AUCTION_ITEM_SOLD.getValue(),
                    Placeholder.parsed("player", item.getBuyerName() == null ? "N/A" : item.getBuyerName()),
                    Placeholder.parsed("price", event.getItem().getFormattedPrice()));

            seller.sendMessage(message);

            INSTANCE.getSounds().get("auction-item-sold").play(seller);
        }
    }
}
