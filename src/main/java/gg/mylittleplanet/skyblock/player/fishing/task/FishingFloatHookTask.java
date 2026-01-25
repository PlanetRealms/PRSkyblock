package gg.mylittleplanet.skyblock.player.fishing.task;

import gg.mylittleplanet.skyblock.player.fishing.task.bite.FishingBiteTasks;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import io.papermc.paper.entity.TeleportFlag;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.FishHook;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ThreadLocalRandom;

@Getter
public class FishingFloatHookTask extends AbstractTask {
    private final @NotNull FishHook fishHook;
    private final @NotNull ArmorStand carrier;
    private final int minWaitTicks;
    private final int maxWaitTicks;

    // Bobbing animation parameters
    private static final double BOB_AMPLITUDE = 0.016;
    private static final double BOB_SPEED = 0.2;

    private double bobPhase = 0.0;
    private double baseY;
    private double previousBobOffset = 0.0;

    private TaskContext fishBiteTask;

    private int executionCount = 0;
    private int waitTicks = 0;

    @Setter
    private boolean frozen;

    public FishingFloatHookTask(@NotNull JavaPlugin plugin,
                                @NotNull FishHook fishHook,
                                @NotNull ArmorStand carrier,
                                int minWaitTicks,
                                int maxWaitTicks) {
        super(plugin);
        this.fishHook = fishHook;
        this.carrier = carrier;
        this.baseY = carrier.getLocation().getY();
        this.minWaitTicks = minWaitTicks;
        this.maxWaitTicks = maxWaitTicks;
        this.startNewCycle();
    }

    public void startNewCycle() {
        this.executionCount = 0;
        this.waitTicks = ThreadLocalRandom.current().nextInt(this.minWaitTicks, this.maxWaitTicks + 1);
        if (this.fishBiteTask != null) {
            this.fishBiteTask.cancel();
            this.fishBiteTask = null;
        }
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

        if (frozen) return;

        // Bobber animation (starts after 10 ticks for stability)
        if (executionCount > 10) {
            // Try to start the bite task once, after the wait time has passed
            if (fishBiteTask == null && (executionCount - 10) >= waitTicks) {
                fishBiteTask = FishingBiteTasks.startRandomFishBite(this);
                return;
            }

            baseY = fishHook.getLocation().getY();
            bobPhase += BOB_SPEED;
            final double bobOffset = -Math.sin(bobPhase) * BOB_AMPLITUDE;

            // Detect when bobber reaches lowest point (bottom of wave)
            // This happens when bobOffset transitions from decreasing to increasing
            if (previousBobOffset < bobOffset && bobOffset < 0)
                this.spawnBobParticle();

            final Location newLocation = carrier.getLocation().clone();
            newLocation.setY(baseY + bobOffset);

            carrier.teleport(newLocation, TeleportFlag.EntityState.RETAIN_PASSENGERS);

            previousBobOffset = bobOffset;
        }

        executionCount++;
    }

    private void spawnBobParticle() {
        final Location hookLocation = fishHook.getLocation();
        final Material liquidType = hookLocation.getBlock().getType();

        if (liquidType == Material.LAVA) {
            final Location spawnBelow = hookLocation.clone().subtract(0.0, 0.04, 0.0);

            spawnBelow.getWorld().spawnParticle(
                    Particle.FLAME,
                    spawnBelow,
                    1,
                    0.15,
                    0.04,
                    0.15,
                    0.02
            );

            hookLocation.getWorld().spawnParticle(
                    Particle.SMOKE,
                    hookLocation.clone().add(0.0, 0.06, 0.0),
                    1,
                    0.15,
                    0.04,
                    0.15,
                    0.02
            );
        } else if (liquidType == Material.WATER) {
            hookLocation.getWorld().spawnParticle(
                    Particle.SPLASH,
                    hookLocation,
                    3,
                    0.15,
                    0.05,
                    0.15,
                    0.1
            );
        }
    }


    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        if (fishBiteTask != null)
            fishBiteTask.cancel();

        this.killEntities();
    }

    private void killEntities() {
        System.out.println("KILL ENTITIES");
        if (fishHook.isValid()) fishHook.remove();
        if (carrier.isValid()) carrier.remove();
    }
}