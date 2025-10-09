package gg.mylittleplanet.skyblock.meteor.tasks;

import gg.mylittleplanet.skyblock.meteor.config.MeteorConfig;
import gg.mylittleplanet.skyblock.meteor.type.MeteorTypeManager;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ThreadLocalRandom;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class MeteorSpawnTask extends AbstractTask {

    private final MeteorTypeManager meteorTypeManager = INSTANCE.getMeteorTypeManager();

    private int nextMeteorTime;
    public MeteorSpawnTask() {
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
    public void onStart(@NotNull TaskContext context) {
        this.resetMeteorTime();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        if (!MeteorConfig.METEOR_ENABLED.get()) return; // the task is still scheduled to not require a reload if they enable meteors

        if (this.nextMeteorTime == 0) {
            this.resetMeteorTime();
            this.meteorTypeManager.getRandomMeteor().spawnMeteorite(this.getRandomLocation());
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
