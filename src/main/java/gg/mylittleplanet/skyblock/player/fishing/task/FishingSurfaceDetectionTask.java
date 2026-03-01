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
        // next-tick prediction
        final Location predicted = current.clone().add(velocity.clone().subtract(new Vector(0, 0.2, 0)));

        if (predicted.getBlock().isLiquid()) {
            taskContext.cancel();
            final Location surface = this.calculateLiquidSurface(predicted);

            if (surface == null) {
                fishHook.remove();
                taskContext.cancel();
                return;
            }
            final var fishingLiquidType = FishingLiquidType.fromBlock(surface.getBlock().getRelative(BlockFace.DOWN));
            if (fishingLiquidType == null) {
                fishHook.remove();
                taskContext.cancel();
                return;
            }

            final var carrier = this.createCarrier(surface.clone().add(0, 0.1, 0));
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

            new PlayerStartFishingEvent(
                    event.getPlayer(),
                    fishHookInstance,
                    fishingLiquidType,
                    surface.getBlock(),
                    fishHook.getMinWaitTime(),
                    fishHook.getMaxWaitTime()
            ).callEvent();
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
        final Location check = location.clone();
        check.setY((int) Math.floor(check.getY()));

        // Must be liquid where we detected impact
        if (!check.getBlock().isLiquid()) return null;

        // If the block above is not liquid, we're at/near a real surface boundary
        final Location above = check.clone().add(0, 1, 0);
        if (!above.getBlock().isLiquid()) 
            // Return the air block just above the liquid, like your old method did
            return above;

        // Otherwise we're inside a liquid column (waterfall/lavafall).
        // Do NOT scan up to the top; keep it local to where it landed.
        // Spawn the carrier just above the current block position (still inside liquid column),
        // so later bobbing uses hook Y without snapping upward.
        return check.clone().add(0, 1, 0);
    }
}
