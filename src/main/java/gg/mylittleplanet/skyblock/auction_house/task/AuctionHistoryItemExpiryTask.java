package gg.mylittleplanet.skyblock.auction_house.task;

import gg.mylittleplanet.skyblock.auction_house.history.AuctionHistoryItem;
import gg.mylittleplanet.skyblock.auction_house.history.AuctionHistoryManager;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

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
        auctionHistoryManager.getValues().stream()
                .filter(AuctionHistoryItem::isExpired)
                .forEach(auctionHistoryManager::removeItemAsync);
    }
}
