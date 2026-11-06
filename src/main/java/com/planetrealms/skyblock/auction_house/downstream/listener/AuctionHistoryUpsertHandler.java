package com.planetrealms.skyblock.auction_house.downstream.listener;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.protocol.communication.auction.AuctionHistoryUpsertNotification;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(AuctionHistoryUpsertNotification.class)
public class AuctionHistoryUpsertHandler implements NotificationHandler<AuctionHistoryUpsertNotification> {
    @Override
    public void handle(@NotNull AuctionHistoryUpsertNotification event) {
        INSTANCE.getAuctionHistoryManager().upsert(event.getItem());
    }
}
