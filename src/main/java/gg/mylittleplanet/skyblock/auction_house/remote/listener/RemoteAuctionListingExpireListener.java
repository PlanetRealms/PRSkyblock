package gg.mylittleplanet.skyblock.auction_house.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseItem;
import gg.mylittleplanet.skyblock.auction_house.remote.event.RemoteAuctionListingExpireEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@MLPRemoteListener(eventType = RemoteAuctionListingExpireEvent.class)
public class RemoteAuctionListingExpireListener implements EventSubscriber<RemoteAuctionListingExpireEvent> {

    @Override
    public void onEvent(@NotNull RemoteAuctionListingExpireEvent event) throws Throwable {
        final AuctionHouseItem item = event.getItem();
        final UUID sellerId = item.getSellerId();
        final Player player = Bukkit.getPlayer(sellerId);

        if (player != null) {
            final MLPPlayer mlpPlayer = MLPSkyblock.INSTANCE.getPlayerManager().getFromCache(sellerId);
            mlpPlayer.addExpiredItem(item);
        }
    }
}
