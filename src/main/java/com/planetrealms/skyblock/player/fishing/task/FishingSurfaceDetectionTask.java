package com.planetrealms.skyblock.player.fishing.task;

import com.planetrealms.skyblock.player.fishing.FishHookInstance;
import com.planetrealms.skyblock.player.fishing.FishHookInstanceManager;
import com.planetrealms.skyblock.player.fishing.FishingLiquidType;
import com.planetrealms.skyblock.player.fishing.event.PlayerStartFishingEvent;
import com.planetrealms.skyblock.player.fishing.event.PlayerThrowFishingHookEvent;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import com.planetrealms.toolkit.task.TaskScheduler;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.FishHook;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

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
        final Location predicted = new Location(
                current.getWorld(),
                current.getX() + velocity.getX(),
                current.getY() + velocity.getY() - 0.2,
                current.getZ() + velocity.getZ(),
                current.getYaw(),
                current.getPitch()
        );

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
        if (zeroVelTicks >= 5 && !current.getBlock().isLiquid()) {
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
        final var world = location.getWorld();
        if (world == null) return null;

        final double locX = location.getX();
        final double locZ = location.getZ();
        final int startX = location.getBlockX();
        final int startY = (int) Math.floor(location.getY());
        final int startZ = location.getBlockZ();

        if (!world.getBlockAt(startX, startY, startZ).isLiquid()) return null;

        if (!world.getBlockAt(startX, startY + 1, startZ).isLiquid())
            return new Location(world, locX, startY + 1, locZ, location.getYaw(), location.getPitch());

        final int maxDown = 160;
        final int horizRadius = 3;

        for (int dy = 0; dy <= maxDown; dy++) {
            final int y = startY - dy;

            if (!world.getBlockAt(startX, y, startZ).isLiquid()) break;

            for (int dx = -horizRadius; dx <= horizRadius; dx++) {
                for (int dz = -horizRadius; dz <= horizRadius; dz++) {
                    if (dx * dx + dz * dz > horizRadius * horizRadius) continue;

                    final int candidateX = startX + dx;
                    final int candidateZ = startZ + dz;

                    if (world.getBlockAt(candidateX, y, candidateZ).isLiquid()
                            && !world.getBlockAt(candidateX, y + 1, candidateZ).isLiquid()) {
                        return new Location(world, locX + dx, y + 1, locZ + dz, location.getYaw(), location.getPitch());
                    }
                }
            }
        }

        return null;
    }
}
