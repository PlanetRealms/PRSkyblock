package gg.mylittleplanet.skyblock.player.fishing.task.bite;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.fishing.FishHookInstance;
import gg.mylittleplanet.skyblock.player.fishing.task.FishingFloatHookTask;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import io.papermc.paper.entity.TeleportFlag;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ThreadLocalRandom;

@Getter
public class FishingBiteRushTask extends AbstractTask {

    private final @NotNull JavaPlugin plugin;
    private final @NotNull FishingFloatHookTask floatHookTask;
    private final @NotNull FishHookInstance fishHookInstance;

    // Speed settings
    private static final double BASE_SPEED = 0.06;
    private static final double MAX_SPEED = 0.18;
    private static final double MIN_SPEED = 0.02;

    // Behavior tuning
    private static final double DIRECTION_WOBBLE_ANGLE = Math.toRadians(35); // Max angle deviation
    private static final double PANIC_BURST_CHANCE = 0.08;                   // 8% chance per tick
    private static final int PANIC_BURST_DURATION = 8;                       // Ticks of panic
    private static final double PANIC_SPEED_MULTIPLIER = 2.5;

    private static final double DIRECTION_CHANGE_CHANCE = 0.12;              // Chance to pick new direction
    private static final double VERTICAL_BOB_AMPLITUDE = 0.015;              // Slight Y movement

    // State
    private double currentSpeed = BASE_SPEED;
    private Vector currentDirection = null;
    private int panicTicksRemaining = 0;
    private int ticksInCurrentDirection = 0;

    public FishingBiteRushTask(@NotNull JavaPlugin plugin,
                               @NotNull FishingFloatHookTask floatHookTask) {
        super(plugin);
        this.plugin = plugin;
        this.floatHookTask = floatHookTask;
        this.fishHookInstance = floatHookTask.getFishHookInstance();
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .continueCondition(fishHookInstance::isValid)
                .duration(80L) // Slightly longer for dramatic effect
                .interval(1L)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void onStart(@NotNull TaskContext context) {
        floatHookTask.setFrozen(false);
        currentSpeed = BASE_SPEED;
        panicTicksRemaining = 0;
    }

    @Override
    public void execute(@NotNull TaskContext context) {
        final MLPPlayer mlpPlayer = fishHookInstance.getOwner();
        final Player player = mlpPlayer.getOnlinePlayer();

        if (player == null) {
            context.cancel();
            return;
        }

        final ThreadLocalRandom random = ThreadLocalRandom.current();
        final Location carrierLoc = floatHookTask.getCarrier().getLocation().clone();
        final Location playerEye = player.getEyeLocation();

        // === Determine base direction (away from player) ===
        Vector awayFromPlayer = carrierLoc.toVector().subtract(playerEye.toVector());
        if (awayFromPlayer.lengthSquared() < 0.001) {
            awayFromPlayer = playerEye.getDirection().multiply(-1);
        }
        awayFromPlayer.setY(0).normalize();

        // === Initialize or update current direction ===
        if (currentDirection == null) {
            currentDirection = awayFromPlayer.clone();
        }

        ticksInCurrentDirection++;

        // Chance to change direction (zig-zag behavior)
        if (random.nextDouble() < DIRECTION_CHANGE_CHANCE || ticksInCurrentDirection > 15) {
            currentDirection = rotateVectorY(awayFromPlayer, random.nextDouble(-DIRECTION_WOBBLE_ANGLE, DIRECTION_WOBBLE_ANGLE));
            ticksInCurrentDirection = 0;
        }

        // === Handle panic bursts ===
        if (panicTicksRemaining > 0) {
            panicTicksRemaining--;
            currentSpeed = Math.min(MAX_SPEED, BASE_SPEED * PANIC_SPEED_MULTIPLIER);
        } else if (random.nextDouble() < PANIC_BURST_CHANCE) {
            // Start a new panic burst
            panicTicksRemaining = PANIC_BURST_DURATION;
            // Sharp direction change during panic
            currentDirection = rotateVectorY(awayFromPlayer, random.nextDouble(-Math.PI / 3, Math.PI / 3));
        } else {
            // Gradually return to base speed with some variance
            currentSpeed = lerp(currentSpeed, BASE_SPEED + random.nextDouble(-0.02, 0.02), 0.15);
            currentSpeed = clamp(currentSpeed, MIN_SPEED, MAX_SPEED);
        }

        // === Apply per-tick wobble for organic feel ===
        Vector wobbledDirection = rotateVectorY(currentDirection, random.nextDouble(-0.1, 0.1));
        wobbledDirection.normalize().multiply(currentSpeed);

        // === Vertical bobbing ===
        double verticalOffset = Math.sin(context.getRunningDuration(CustomTimeUnit.TICKS) * 0.4) * VERTICAL_BOB_AMPLITUDE;
        wobbledDirection.setY(verticalOffset);

        // === Apply movement ===
        carrierLoc.add(wobbledDirection);

        // Clamp Y to water surface (adjust if you track water level differently)
        double baseY = floatHookTask.getCarrier().getLocation().getY();
        carrierLoc.setY(baseY + verticalOffset);

        floatHookTask.getCarrier().teleport(carrierLoc, TeleportFlag.EntityState.RETAIN_PASSENGERS);
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        // Transition to minigame or cleanup
    }

    // === Utility Methods ===

    private Vector rotateVectorY(Vector vec, double angleRadians) {
        double cos = Math.cos(angleRadians);
        double sin = Math.sin(angleRadians);
        double x = vec.getX() * cos - vec.getZ() * sin;
        double z = vec.getX() * sin + vec.getZ() * cos;
        return new Vector(x, vec.getY(), z);
    }

    private double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}