package com.planetrealms.skyblock.auction_house.downstream.listener;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.protocol.communication.auction.AuctionListingUpsertNotification;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(AuctionListingUpsertNotification.class)
public class AuctionListingUpsertHandler implements NotificationHandler<AuctionListingUpsertNotification> {
    @Override
    public void handle(@NotNull AuctionListingUpsertNotification event) {
        INSTANCE.getAuctionHouseManager().upsert(event.getItem());
    }
}
