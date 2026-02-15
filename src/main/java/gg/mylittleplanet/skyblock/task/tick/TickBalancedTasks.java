package gg.mylittleplanet.skyblock.task.tick;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.auction_house.task.AuctionHouseItemExpiryTask;
import gg.mylittleplanet.skyblock.item.db.task.ItemScannerTask;
import gg.mylittleplanet.skyblock.meteor.task.MeteorSpawnTask;
import gg.mylittleplanet.skyblock.meteor.task.MeteorTickTask;
import gg.mylittleplanet.skyblock.planet.advertisement.bid.PlanetAdvertisementBidTask;
import gg.mylittleplanet.skyblock.planet.crops.task.PlanetCropsGrowthTask;
import gg.mylittleplanet.skyblock.planet.data.task.PlanetDataTimeCheckTask;
import gg.mylittleplanet.skyblock.planet.ore_generator.task.PlanetOreGeneratorTask;
import gg.mylittleplanet.skyblock.planet.spawners.tasks.PlanetSpawnerTask;
import gg.mylittleplanet.skyblock.player.momentum.task.MomentumTask;
import gg.mylittleplanet.skyblock.player.pet.egg.task.PetEggHatchingTask;
import gg.mylittleplanet.toolkit.task.tick.TickBalancedScheduler;
import gg.mylittleplanet.toolkit.task.tick.TickLoadDistributor;
import lombok.experimental.UtilityClass;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@UtilityClass
public class TickBalancedTasks {
    private final TickBalancedScheduler scheduler = new TickBalancedScheduler(new TickLoadDistributor(
            INSTANCE,
            INSTANCE.getTaskScheduler(),
            MLPSkyblock.DEBUG_LOGGER,
            DebugSourceImpl.TICK_LOAD_DISTRIBUTOR
    ), 1, 10);

    public static void scheduleAll() {
        scheduler.schedule(new PlanetCropsGrowthTask(), 2);
        scheduler.schedule(new PetEggHatchingTask(INSTANCE), 3);
        scheduler.schedule(new PlanetOreGeneratorTask(INSTANCE), 5);
        scheduler.schedule(new AuctionHouseItemExpiryTask(), 1);
        scheduler.schedule(new PlanetDataTimeCheckTask(), 1);
        scheduler.schedule(new PlanetSpawnerTask(INSTANCE), 5);
        scheduler.schedule(new MomentumTask(), 1);
        scheduler.schedule(new MeteorSpawnTask(), 2);
        scheduler.schedule(new MeteorTickTask(), 3);
        scheduler.schedule(new PlanetAdvertisementBidTask(), 1);
        scheduler.schedule(new ItemScannerTask(INSTANCE, INSTANCE.getItemTracker()));
    }

    public static void cancelAll() {
        scheduler.cancelAllTasks();
    }
}
