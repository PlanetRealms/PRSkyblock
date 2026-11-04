package com.planetrealms.skyblock.auction_house.downstream.listener;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.protocol.communication.auction.AuctionHistoryRemoveNotification;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(AuctionHistoryRemoveNotification.class)
public class AuctionHistoryRemoveHandler implements NotificationHandler<AuctionHistoryRemoveNotification> {
    @Override
    public void handle(@NotNull AuctionHistoryRemoveNotification event) {
        INSTANCE.getAuctionHistoryManager().remove(event.getAuctionId());
    }
}
