package com.planetrealms.skyblock.auction_house.task;

import com.planetrealms.skyblock.auction_house.history.AuctionHistoryItem;
import com.planetrealms.skyblock.auction_house.history.AuctionHistoryManager;
import com.planetrealms.toolkit.date.CustomTimeUnit;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class AuctionHistoryItemExpiryTask extends AbstractTask {

    public AuctionHistoryItemExpiryTask() {
        super(INSTANCE);
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .interval(5L)
                .timeUnit(CustomTimeUnit.MINUTES)
                .async(true)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        final AuctionHistoryManager auctionHistoryManager = INSTANCE.getAuctionHistoryManager();
        // FIXME this is the same issue. We don't know which server should handle the expiration.
        auctionHistoryManager.getValues().stream()
                .filter(AuctionHistoryItem::isExpired)
                .forEach(auctionHistoryManager::removeItemAsync);
    }
}
