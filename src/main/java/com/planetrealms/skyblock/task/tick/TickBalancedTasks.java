package com.planetrealms.skyblock.task.tick;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.auction_house.task.AuctionHouseItemExpiryTask;
import com.planetrealms.skyblock.item.db.task.ItemScannerTask;
import com.planetrealms.skyblock.meteor.task.MeteorSpawnTask;
import com.planetrealms.skyblock.meteor.task.MeteorTickTask;
import com.planetrealms.skyblock.planet.advertisement.bid.PlanetAdvertisementBidTask;
import com.planetrealms.skyblock.planet.crops.task.PlanetCropsGrowthTask;
import com.planetrealms.skyblock.planet.data.task.PlanetDataTimeCheckTask;
import com.planetrealms.skyblock.planet.ore_generator.task.PlanetOreGeneratorTask;
import com.planetrealms.skyblock.planet.spawners.tasks.PlanetSpawnerTask;
import com.planetrealms.skyblock.player.chat.task.ChatCompletionTask;
import com.planetrealms.skyblock.player.glow.PlayerGlowTask;
import com.planetrealms.skyblock.player.item.held.PlayerHeldItemCheckTask;
import com.planetrealms.skyblock.player.momentum.task.MomentumTask;
import com.planetrealms.skyblock.player.pet.egg.task.PetEggHatchingTask;
import com.planetrealms.skyblock.player.playtime.PlayerPlaytimeTask;
import com.planetrealms.toolkit.task.tick.TickBalancedScheduler;
import com.planetrealms.toolkit.task.tick.TickLoadDistributor;
import lombok.experimental.UtilityClass;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@UtilityClass
public class TickBalancedTasks {
    private final TickBalancedScheduler scheduler = new TickBalancedScheduler(new TickLoadDistributor(
            INSTANCE,
            INSTANCE.getTaskScheduler(),
            PRSkyblock.DEBUG_LOGGER,
            DebugSourceImpl.TICK_BALANCED_TASKS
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
        scheduler.schedule(new ItemScannerTask(INSTANCE));
        scheduler.schedule(new ChatCompletionTask(INSTANCE), 1);
        scheduler.schedule(new PlayerGlowTask(INSTANCE), 2);
        scheduler.schedule(new PlayerHeldItemCheckTask(INSTANCE), 3);
        scheduler.schedule(new PlayerPlaytimeTask(INSTANCE), 1);
    }

    public static void cancelAll() {
        scheduler.cancelAllTasks();
    }
}
