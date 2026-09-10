package com.planetrealms.skyblock.meteor.task;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.meteor.config.MeteorConfig;
import com.planetrealms.skyblock.meteor.type.MeteorTypeManager;
import com.planetrealms.toolkit.date.CustomTimeUnit;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ThreadLocalRandom;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class MeteorSpawnTask extends AbstractTask {

    private final MeteorTypeManager meteorTypeManager = INSTANCE.getMeteorTypeManager();

    private int nextMeteorTime;

    public MeteorSpawnTask() {
        super(INSTANCE);
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .interval(1L)
                .timeUnit(CustomTimeUnit.SECONDS)
                .async(true)
                .build();
    }

    @Override
    public void onStart(@NotNull TaskContext context) {
        this.resetMeteorTime();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        if (!MeteorConfig.METEOR_ENABLED.get())
            return; // the task is still scheduled to not require a reload if they enable meteors

        DEBUG_LOGGER.debug(
                DebugSourceImpl.NETHER_METEOR,
                String.format(
                        "Next meteor in %d seconds",
                        this.nextMeteorTime
                )
        );
        if (this.nextMeteorTime == 0) {
            this.resetMeteorTime();
            final var loc = this.getRandomLocation();
            DEBUG_LOGGER.info(
                    DebugSourceImpl.NETHER_METEOR,
                    "Spawning meteor at " + loc
            );
            this.meteorTypeManager.getRandomMeteor().spawnMeteorite(loc);
            return;
        }

        this.nextMeteorTime--;
    }

    private Location getRandomLocation() {
        final World world = Bukkit.getWorld(MeteorConfig.METEOR_WORLD.get());
        final int radius = MeteorConfig.METEOR_RADIUS.get();

        final int x = this.generateCoordinate(radius);
        final int y = MeteorConfig.METEOR_SPAWN_HEIGHT.get();
        final int z = this.generateCoordinate(radius);

        return new Location(world, x, y, z);
    }

    private int generateCoordinate(int radius) {
        return ThreadLocalRandom.current().nextInt(-radius, radius);
    }

    private void resetMeteorTime() {
        this.nextMeteorTime = ThreadLocalRandom.current().nextInt(MeteorConfig.METEOR_MIN_TIME.get(), MeteorConfig.METEOR_MAX_TIME.get());
    }
}
