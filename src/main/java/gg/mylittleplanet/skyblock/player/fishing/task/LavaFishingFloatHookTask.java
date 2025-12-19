package gg.mylittleplanet.skyblock.player.fishing.task;

import gg.mylittleplanet.skyblock.player.fishing.task.bite.LavaFishJumpBiteTask;
import gg.mylittleplanet.skyblock.player.fishing.task.bite.LavaFishLineBiteTask;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import io.papermc.paper.entity.TeleportFlag;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.FishHook;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class LavaFishingFloatHookTask extends AbstractTask {

    private final @NotNull FishHook fishHook;
    private final @NotNull ArmorStand carrier;

    // Bobbing animation parameters
    private static final double BOB_AMPLITUDE = 0.016;
    private static final double BOB_SPEED = 0.2;

    private static final double MIN_FISH_DISTANCE = 1.75;
    private static final double MAX_FISH_DISTANCE = 5.5;
    private static final Random RANDOM = new Random();

    private double bobPhase = 0.0;
    private double baseY;

    private TaskContext fishBiteTask;

    public LavaFishingFloatHookTask(@NotNull JavaPlugin plugin,
                                    @NotNull FishHook fishHook,
                                    @NotNull ArmorStand carrier) {
        super(plugin);
        this.fishHook = fishHook;
        this.carrier = carrier;
        this.baseY = carrier.getLocation().getY();
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .continueCondition(this::isValid)
                .interval(1L)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    private boolean isValid() {
        return fishHook.isValid() && carrier.isValid();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        // Keep entities fire-free
        this.fishHook.setFireTicks(0);
        this.carrier.setFireTicks(0);

        // Bobber animation (starts after 10 ticks for stability)
        if (taskContext.getExecutionCount() > 10) {
            if (fishBiteTask == null)
                this.startRandomFishBite();

            baseY = fishHook.getLocation().getY();
            fishHook.setInvisible(true);

            bobPhase += BOB_SPEED;
            final double bobOffset = -Math.sin(bobPhase) * BOB_AMPLITUDE;

            final Location newLocation = carrier.getLocation().clone();
            newLocation.setY(baseY + bobOffset);

            // Eject passengers before teleporting, then re-add
            carrier.teleport(newLocation, TeleportFlag.EntityState.RETAIN_PASSENGERS);
        }
    }

    // FIXME move to different class
    private void startRandomFishBite() {
        final Location hookLoc = fishHook.getLocation();
        final Location lavaLoc = this.findRandomLavaLocation(hookLoc);

        if (lavaLoc != null) {
            final var task = RANDOM.nextDouble() > 0.5
                    ? new LavaFishLineBiteTask(INSTANCE, fishHook, lavaLoc)
                    : new LavaFishJumpBiteTask(INSTANCE, fishHook, lavaLoc);
            fishBiteTask = INSTANCE.getTaskScheduler().schedule(task);
        }
    }

    // FIXME move to different class
    private Location findRandomLavaLocation(Location hookLoc) {
        final World world = hookLoc.getWorld();
        if (world == null) return null;

        for (int attempts = 0; attempts < 50; attempts++) {
            final double angle = RANDOM.nextDouble() * 2 * Math.PI;
            final double distance = MIN_FISH_DISTANCE + (RANDOM.nextDouble() * (MAX_FISH_DISTANCE - MIN_FISH_DISTANCE));
            final double x = hookLoc.getX() + Math.cos(angle) * distance;
            final double z = hookLoc.getZ() + Math.sin(angle) * distance;
            final double y = hookLoc.getY();

            final Location candidate = new Location(world, x, y, z);

            if (hookLoc.distance(candidate) < MIN_FISH_DISTANCE) continue;

            final Block block = candidate.getBlock();
            final Block below = block.getRelative(0, -1, 0);

            if ((block.getType() == Material.LAVA || block.getType() == Material.LAVA_CAULDRON) &&
                    (below.getType() == Material.LAVA || below.getType() == Material.LAVA_CAULDRON)) {
                return candidate;
            }
        }
        return null;
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        if (fishBiteTask != null)
            fishBiteTask.cancel();
    }
}
