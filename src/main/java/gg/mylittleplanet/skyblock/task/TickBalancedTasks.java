package gg.mylittleplanet.skyblock.task;

import gg.mylittleplanet.skyblock.auction_house.task.AuctionHouseItemExpiryTask;
import gg.mylittleplanet.skyblock.meteor.tasks.MeteorSpawnTask;
import gg.mylittleplanet.skyblock.meteor.tasks.MeteorTickTask;
import gg.mylittleplanet.skyblock.planet.advertisement.bid.PlanetAdvertisementBidTask;
import gg.mylittleplanet.skyblock.planet.crops.task.PlanetCropsGrowthTask;
import gg.mylittleplanet.skyblock.planet.data.tasks.PlanetDataTimeCheckTask;
import gg.mylittleplanet.skyblock.planet.ore_generator.tasks.PlanetOreGeneratorTask;
import gg.mylittleplanet.skyblock.planet.spawners.tasks.PlanetSpawnerTask;
import gg.mylittleplanet.skyblock.planet.upgrade.task.PlanetLevelProgressTask;
import gg.mylittleplanet.skyblock.player.momentum.task.MomentumTask;
import gg.mylittleplanet.skyblock.player.pet.egg.task.PetEggHatchingTask;
import lombok.experimental.UtilityClass;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@UtilityClass
public class TickBalancedTasks {
    private final TickBalancedScheduler scheduler = new TickBalancedScheduler(new TickLoadDistributor(INSTANCE), 1, 10);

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
        scheduler.schedule(new PlanetLevelProgressTask(), 1);
    }

    public static void cancelAll() {
        scheduler.cancelAllTasks();
    }
}
