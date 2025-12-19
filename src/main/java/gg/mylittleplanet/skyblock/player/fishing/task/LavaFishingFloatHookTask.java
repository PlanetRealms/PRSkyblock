package gg.mylittleplanet.skyblock.player.fishing.task;

import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import io.papermc.paper.entity.TeleportFlag;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.FishHook;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class LavaFishingFloatHookTask extends AbstractTask {
    private final @NotNull FishHook fishHook;
    private final @NotNull ArmorStand carrier;

    // Bobbing animation parameters
    private static final double BOB_AMPLITUDE = 0.016;
    private static final double BOB_SPEED = 0.2;

    private double bobPhase = 0.0;
    private double baseY;

    // Fish bite detection
    private boolean fishBiteTriggered = false;
    private static final Random RANDOM = new Random();
    private static final double MIN_FISH_DISTANCE = 1.75; // Min distance fish spawns from hook
    private static final double MAX_FISH_DISTANCE = 5.5; // Max distance fish spawns from hook

    private final int biteWaitTicks;

    public LavaFishingFloatHookTask(@NotNull JavaPlugin plugin,
                                    @NotNull FishHook fishHook,
                                    @NotNull ArmorStand carrier) {
        super(plugin);
        this.fishHook = fishHook;
        this.carrier = carrier;
        this.baseY = carrier.getLocation().getY();
        // Randomize initial bite wait time
        this.biteWaitTicks = fishHook.getMinWaitTime() + RANDOM.nextInt(fishHook.getMaxWaitTime() - fishHook.getMinWaitTime());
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

    private Location findRandomLavaLocation(Location hookLoc) {
        final World world = hookLoc.getWorld();
        if (world == null) return null;

        // Try up to 50 random locations
        for (int attempts = 0; attempts < 50; attempts++) {
            // Generate random location within horizontal radius, same Y level
            final double angle = RANDOM.nextDouble() * 2 * Math.PI;
            final double distance = MIN_FISH_DISTANCE + (RANDOM.nextDouble() * (MAX_FISH_DISTANCE - MIN_FISH_DISTANCE));
            final double x = hookLoc.getX() + Math.cos(angle) * distance;
            final double z = hookLoc.getZ() + Math.sin(angle) * distance;
            final double y = hookLoc.getY();

            final Location candidate = new Location(world, x, y, z);

            // Verify actual distance (in case of rounding)
            if (hookLoc.distance(candidate) < MIN_FISH_DISTANCE) continue;

            // Check if this block and below it are lava
            final Block block = candidate.getBlock();
            final Block below = block.getRelative(0, -1, 0);

            if ((block.getType() == Material.LAVA || block.getType() == Material.LAVA_CAULDRON) &&
                    (below.getType() == Material.LAVA || below.getType() == Material.LAVA_CAULDRON)) {
                return candidate;
            }
        }
        return null; // No lava found nearby
    }


    private void triggerFishBite() {
        if (fishBiteTriggered) return;

        final Location hookLoc = fishHook.getLocation();
        final Location lavaLoc = findRandomLavaLocation(hookLoc);

        if (lavaLoc != null) {
            // Spawn lava drip particles at the fish location
            final World world = lavaLoc.getWorld();
            world.spawnParticle(Particle.DRIPPING_LAVA, lavaLoc, 10, 0.3, 0.3, 0.3, 0.01);

            fishBiteTriggered = true;
            System.out.println("Fish bite triggered at: " + lavaLoc); // Debug
        }
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        this.fishHook.setFireTicks(0);
        this.carrier.setFireTicks(0);

        // Handle fish bite timing
        if (!fishBiteTriggered && taskContext.getExecutionCount() >= biteWaitTicks)
            triggerFishBite();

        if (taskContext.getExecutionCount() > 10) {
            baseY = fishHook.getLocation().getY();

            bobPhase += BOB_SPEED;
            final double bobOffset = -Math.sin(bobPhase) * BOB_AMPLITUDE;

            final Location newLocation = carrier.getLocation().clone();
            newLocation.setY(baseY + bobOffset);

            carrier.teleport(newLocation, TeleportFlag.EntityState.RETAIN_PASSENGERS);
        }
    }
}
