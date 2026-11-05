package com.planetrealms.skyblock.auction_house.downstream.listener;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.protocol.communication.auction.AuctionListingRemoveNotification;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(AuctionListingRemoveNotification.class)
public class AuctionListingRemoveHandler implements NotificationHandler<AuctionListingRemoveNotification> {
    @Override
    public void handle(@NotNull AuctionListingRemoveNotification event) {
        INSTANCE.getAuctionHouseManager().removeFromCache(event.getAuctionId());
    }
}
