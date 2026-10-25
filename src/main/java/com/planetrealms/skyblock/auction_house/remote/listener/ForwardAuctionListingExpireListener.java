package com.planetrealms.skyblock.auction_house.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.auction_house.AuctionHouseItem;
import com.planetrealms.skyblock.auction_house.remote.event.ForwardAuctionListingExpireEvent;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

@PRRemoteListener(ForwardAuctionListingExpireEvent.class)
public class ForwardAuctionListingExpireListener implements SkyblockRemoteEventSubscriber<ForwardAuctionListingExpireEvent> {

    @Override
    public void onEventInternal(@NotNull ForwardAuctionListingExpireEvent event) {
        final AuctionHouseItem item = event.getItem();
        final UUID sellerId = item.getSellerId();

        final PRPlayer prPlayer = PRSkyblock.INSTANCE.getPlayerManager().getFromCache(sellerId);
        if (prPlayer == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_DATA,
                    "Could not add expired auction item for player " + sellerId + " because player is null in cache"
            );
            return;
        }

        prPlayer.addExpiredItem(item);
    }
}
