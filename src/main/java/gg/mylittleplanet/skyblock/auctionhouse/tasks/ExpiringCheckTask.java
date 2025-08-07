package gg.mylittleplanet.skyblock.auctionhouse.tasks;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.auctionhouse.AuctionHouseItem;
import gg.mylittleplanet.skyblock.auctionhouse.AuctionHouseManager;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.jetbrains.annotations.NotNull;

public class ExpiringCheckTask extends AbstractTask {

    public ExpiringCheckTask() {
        super(MLPSkyblock.INSTANCE);
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration
                .builder()
                .interval(1L)
                .timeUnit(CustomTimeUnit.SECONDS)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        final AuctionHouseManager auctionHouseManager = MLPSkyblock.INSTANCE.getAuctionHouseManager();
        auctionHouseManager.getValues().stream()
                .filter(AuctionHouseItem::isExpired)
                .forEach(item -> auctionHouseManager.removeItem(item, success -> {}));
    }
}
