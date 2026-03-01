package gg.mylittleplanet.skyblock.player.fishing.task;

import gg.mylittleplanet.skyblock.player.fishing.FishHookInstance;
import gg.mylittleplanet.skyblock.player.fishing.FishHookInstanceManager;
import gg.mylittleplanet.skyblock.player.fishing.FishingLiquidType;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerStartFishingEvent;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerThrowFishingHookEvent;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.FishHook;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class FishingSurfaceDetectionTask extends AbstractTask {
    private final FishHookInstanceManager fishHookManager = INSTANCE.getFishHookInstanceManager();
    private final @NotNull PlayerThrowFishingHookEvent event;
    private final FishHook fishHook;

    private int zeroVelTicks = 0;

    public FishingSurfaceDetectionTask(@NotNull JavaPlugin plugin, @NotNull PlayerThrowFishingHookEvent event) {
        super(plugin);
        this.event = event;
        this.fishHook = event.getHook();
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .continueCondition(ctx -> fishHook.isValid())
                .interval(1L)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        final Location current = fishHook.getLocation();
        final var velocity = fishHook.getVelocity();
        final Location predicted = current.clone()
                .add(velocity.clone().subtract(new Vector(0, 0.2, 0)));
        System.out.println("PREDICTED: " + predicted + " | VELOCITY: " + velocity);

        if (velocity.isZero()) 
            zeroVelTicks++;
         else 
            zeroVelTicks = 0;
         
         // Stop all this custom logic if the hook is already attached to an entity (e.g. bobber hit a mob)
         if (fishHook.getState() == FishHook.HookState.HOOKED_ENTITY) {
            taskContext.cancel();
            return;
         }

        // Only remove if it's been zero for a short window and we're not in liquid
        if (zeroVelTicks >= 5 && !fishHook.getLocation().getBlock().isLiquid()) {
            fishHook.remove();
            taskContext.cancel();
            return;
        }

        if (predicted.getBlock().isLiquid()) {
            taskContext.cancel();
            final Location surface = this.calculateLiquidSurface(predicted);

            if (surface == null) {
                fishHook.remove();
                return;
            }

            final var fishingLiquidType = FishingLiquidType.fromBlock(
                    surface.getBlock().getRelative(BlockFace.DOWN));
            if (fishingLiquidType == null) {
                fishHook.remove();
                return;
            }

            Location targetSurface = surface.clone().add(0, 0.1, 0);
            targetSurface.setX(predicted.getX());
            targetSurface.setZ(predicted.getZ());

            // Spawn the carrier at the ENTRY point, not the final surface
            final var carrier = this.createCarrier(predicted.clone());
            fishHook.setInvulnerable(true);
            fishHook.setFireTicks(0);

            final FishHookInstance fishHookInstance = new FishHookInstance(
                    new TaskScheduler(),
                    event.getRodItem(),
                    fishHook,
                    event.getPlayer(),
                    carrier
            );
            fishHookManager.add(fishHook.getUniqueId(), fishHookInstance);

            // Smoothly descend to surface, THEN start the fishing phase
            fishHookInstance.getTaskScheduler().schedule(
                    new FishingHookDescentTask(
                            this.getPlugin(), carrier, fishHook,
                            predicted, targetSurface,
                            () -> new PlayerStartFishingEvent(
                                    event.getPlayer(),
                                    fishHookInstance,
                                    fishingLiquidType,
                                    surface.getBlock(),
                                    fishHook.getMinWaitTime(),
                                    fishHook.getMaxWaitTime()
                            ).callEvent()
                    )
            );
        }
    }

    private ArmorStand createCarrier(@NotNull Location loc) {
        final ArmorStand as = loc.getWorld().spawn(loc, ArmorStand.class, stand -> {
            stand.setInvisible(true);
            stand.setPersistent(false);
            stand.setRemoveWhenFarAway(false);
            stand.setGravity(false);
            stand.setMarker(true);
            stand.setInvulnerable(true);
            stand.setSmall(true);
        });

        as.setFireTicks(0);
        as.addPassenger(fishHook);
        return as;
    }

    private @Nullable Location calculateLiquidSurface(@NotNull Location location) {
        final Location start = location.clone();
        start.setY((int) Math.floor(start.getY()));

        if (!start.getBlock().isLiquid()) return null;

        // A "surface position" is the AIR (or non-liquid) block directly above a liquid block.
        // We return the position ABOVE the liquid (like your original code).
        java.util.function.Function<Location, Location> surfaceAboveIfAny = (liquidBlockLoc) -> {
            if (!liquidBlockLoc.getBlock().isLiquid()) return null;
            final Location above = liquidBlockLoc.clone().add(0, 1, 0);
            if (above.getBlock().isLiquid()) return null;
            return above;
        };

        // First: if we're already at a surface boundary, return it.
        Location immediate = surfaceAboveIfAny.apply(start);
        if (immediate != null) return immediate;

        // We are in a column (liquid above). We search DOWN for a surface,
        // but at each Y we also check a small horizontal radius to find the pool surface.
        final int maxDown = 160;      // maximum vertical distance to search down
        final int horizRadius = 3;    // search radius around the fall at each level
        final int maxYChecks = 160;   // safety: same as maxDown

        Location levelCenter = start.clone();

        for (int dy = 0; dy <= maxYChecks; dy++) {
            Location level = levelCenter.clone().add(0, -dy, 0);

            // If we've left liquid entirely, stop; no surface connected below this point
            // (this prevents scanning through caves/air forever).
            if (!level.getBlock().isLiquid()) break;

            // Search this Y-level around the fall for any surface
            for (int dx = -horizRadius; dx <= horizRadius; dx++) {
                for (int dz = -horizRadius; dz <= horizRadius; dz++) {
                    // (optional) circle mask to reduce checks a bit
                    if (dx * dx + dz * dz > horizRadius * horizRadius) continue;

                    Location candidateLiquid = level.clone().add(dx, 0, dz);
                    Location surface = surfaceAboveIfAny.apply(candidateLiquid);
                    if (surface != null) {
                        return surface;
                    }
                }
            }

            if (dy == maxDown) break;
        }

        return null; // caller will remove hook as you require
    }
}
