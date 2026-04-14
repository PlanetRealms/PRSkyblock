package gg.mylittleplanet.skyblock.player.fishing.task;

import gg.mylittleplanet.skyblock.player.fishing.FishHookInstance;
import gg.mylittleplanet.skyblock.player.fishing.FishingLiquidType;
import gg.mylittleplanet.skyblock.player.fishing.task.bite.FishingBiteTasks;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import io.papermc.paper.entity.TeleportFlag;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.FishHook;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ThreadLocalRandom;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Getter
public class FishingFloatHookTask extends AbstractTask {
    private final @NotNull FishHookInstance fishHookInstance;
    private final @NotNull FishHook fishHook;
    private final @NotNull ArmorStand carrier;
    private final @NotNull FishingLiquidType liquidType;
    private final int minWaitTicks;
    private final int maxWaitTicks;
    private final @NotNull FishingFloatHookParticles particles;

    // Bobbing animation parameters
    private static final double BOB_AMPLITUDE = 0.016;
    private static final double BOB_SPEED = 0.2;

    private double bobPhase = 0.0;
    private final double originalY;
    private double previousBobOffset = 0.0;

    private TaskContext fishBiteTask;

    private int executionCount = 0;
    private int waitTicks = 0;

    @Setter
    private boolean frozen;

    public FishingFloatHookTask(@NotNull JavaPlugin plugin,
                                @NotNull FishHookInstance fishHookInstance,
                                @NotNull FishingLiquidType liquidType,
                                int minWaitTicks,
                                int maxWaitTicks) {
        super(plugin);
        this.fishHookInstance = fishHookInstance;
        this.fishHook = fishHookInstance.getFishHook();
        this.carrier = fishHookInstance.getCarrier();
        this.originalY = carrier.getLocation().getY();
        this.minWaitTicks = minWaitTicks;
        this.maxWaitTicks = maxWaitTicks;
        this.liquidType = liquidType;
        this.particles = new FishingFloatHookParticles(liquidType);
        this.startNewCycle();
    }

    public void startNewCycle() {
        if (this.fishBiteTask != null) {
            this.fishBiteTask.cancel();
            this.fishBiteTask = null;
        }

        this.executionCount = 0;
        this.bobPhase = 0.0;
        this.previousBobOffset = 0.0;
        this.waitTicks = (this.minWaitTicks == -1 || this.maxWaitTicks == -1)
                ? -1
                : ThreadLocalRandom.current().nextInt(this.minWaitTicks, this.maxWaitTicks);

        this.resetHookLocation();
        this.frozen = false;
    }

    public void resetHookLocation() {
        final Location loc = fishHook.getLocation().clone();
        loc.setY(originalY);
        carrier.teleport(loc, TeleportFlag.EntityState.RETAIN_PASSENGERS);
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .continueCondition(ctx -> fishHookInstance.isValid())
                .interval(1L)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        // Keep entities fire-free
        this.fishHook.setFireTicks(0);
        this.carrier.setFireTicks(0);

        if (frozen) return;

        // Bobber animation (starts after 10 ticks for stability)
        if (executionCount > 10) {
            // Try to start the bite task once, after the wait time has passed
            if (fishBiteTask == null && (executionCount - 10) >= waitTicks && waitTicks != -1) {
                fishBiteTask = FishingBiteTasks.startRandomFishBite(this);
                return;
            }

            final double currY = fishHook.getLocation().getY();
            bobPhase += BOB_SPEED;
            final double bobOffset = -Math.sin(bobPhase) * BOB_AMPLITUDE;

            // Detect when bobber reaches lowest point (bottom of wave)
            // This happens when bobOffset transitions from decreasing to increasing
            if (previousBobOffset < bobOffset && bobOffset < 0)
                particles.spawnSplashEffect(fishHook.getLocation());

            final Location newLocation = carrier.getLocation().clone();
            newLocation.setY(currY + bobOffset);

            carrier.teleport(newLocation, TeleportFlag.EntityState.RETAIN_PASSENGERS);

            previousBobOffset = bobOffset;
        }

        executionCount++;
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        fishHookInstance.killHook();
        INSTANCE.getFishHookInstanceManager().remove(fishHook.getUniqueId());
    }
}