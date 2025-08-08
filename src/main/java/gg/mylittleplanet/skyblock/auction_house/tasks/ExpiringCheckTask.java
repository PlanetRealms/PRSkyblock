package gg.mylittleplanet.skyblock.auction_house.tasks;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseItem;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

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
                .forEach(item -> {
                    auctionHouseManager.removeItem(item, success -> {
                        if (success) {
                            INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, ctx -> {
                                final MLPPlayer player = INSTANCE.getPlayerManager().get(item.getSellerId());
                                player.addExpiredItem(item);
                            }));
                        }
                    });
                });
    }
}
