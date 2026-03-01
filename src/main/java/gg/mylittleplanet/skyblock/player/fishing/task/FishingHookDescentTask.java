package gg.mylittleplanet.skyblock.player.fishing.task;

import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import io.papermc.paper.entity.TeleportFlag;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.FishHook;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

public class FishingHookDescentTask extends AbstractTask {

    private final ArmorStand carrier;
    private final FishHook fishHook;
    private final Location startLocation;
    private final Location targetSurface;
    private final Runnable onArrival;

    // How fast the carrier moves toward the target per tick (blocks/tick)
    private static final double DESCENT_SPEED = 0.45;

    private int ticksElapsed = 0;
    private final int totalTicks;

    public FishingHookDescentTask(
            @NotNull JavaPlugin plugin,
            @NotNull ArmorStand carrier,
            @NotNull FishHook fishHook,
            @NotNull Location startLocation,
            @NotNull Location targetSurface,
            @NotNull Runnable onArrival
    ) {
        super(plugin);
        this.carrier = carrier;
        this.fishHook = fishHook;
        this.startLocation = startLocation.clone();
        this.targetSurface = targetSurface.clone();
        this.onArrival = onArrival;

        // Guard against weird cross-world calls
        if (this.startLocation.getWorld() == null || this.targetSurface.getWorld() == null
                || this.startLocation.getWorld() != this.targetSurface.getWorld()) {
            this.totalTicks = 2;
        } else {
            double distance = this.startLocation.distance(this.targetSurface);
            this.totalTicks = Math.max(2, (int) Math.ceil(distance / DESCENT_SPEED));
        }
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .continueCondition(ctx -> fishHook.isValid() && carrier.isValid())
                .interval(1L)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        // Keep them from burning if they pass through lava/fire/etc
        fishHook.setFireTicks(0);
        carrier.setFireTicks(0);

        // If the hook got detached somehow, stop
        if (!carrier.getPassengers().contains(fishHook)) {
            taskContext.cancel();
            return;
        }

        ticksElapsed++;

        double progress = Math.min(1.0, (double) ticksElapsed / (double) totalTicks);

        // Ease-out quad: starts faster, slows near the end
        double eased = 1.0 - (1.0 - progress) * (1.0 - progress);

        double x = lerp(startLocation.getX(), targetSurface.getX(), eased);
        double y = lerp(startLocation.getY(), targetSurface.getY(), eased);
        double z = lerp(startLocation.getZ(), targetSurface.getZ(), eased);

        Location interpolated = new Location(
                startLocation.getWorld(),
                x, y, z,
                carrier.getLocation().getYaw(),
                carrier.getLocation().getPitch()
        );

        // Retain passengers so the hook stays attached while moving
        carrier.teleport(interpolated, TeleportFlag.EntityState.RETAIN_PASSENGERS);

        if (progress >= 1.0) {
            taskContext.cancel();
            // Important: run callback AFTER cancel to avoid re-entrancy surprises
            onArrival.run();
        }
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        // No-op by default.
        // If you want: if (reason == CompletionReason.CANCELLED) { ... }
        // Avoid calling onArrival here because we already call it only on successful arrival.
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }
}