package gg.mylittleplanet.skyblock.player.fishing.task.bite;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.fishing.FishHookInstance;
import gg.mylittleplanet.skyblock.player.fishing.FishingLiquidType;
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
import org.jetbrains.annotations.Nullable;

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
    private static final double DIRECTION_WOBBLE_ANGLE = Math.toRadians(35);
    private static final double PANIC_BURST_CHANCE = 0.08;
    private static final int PANIC_BURST_DURATION = 8;
    private static final double PANIC_SPEED_MULTIPLIER = 2.5;
    private static final double DIRECTION_CHANGE_CHANCE = 0.12;
    private static final double VERTICAL_BOB_AMPLITUDE = 0.015;

    // Smoothing factors (0 = no smoothing, 1 = instant)
    private static final double DIRECTION_SMOOTHING = 0.12;      // How fast direction catches up
    private static final double SPEED_SMOOTHING = 0.08;          // How fast speed changes
    private static final double PANIC_DIRECTION_SMOOTHING = 0.25; // Faster turning during panic
    private static final double BOUNDARY_SMOOTHING = 0.2;        // Turn speed when avoiding land

    // Boundary detection
    private static final double LOOKAHEAD_DISTANCE = 0.5;
    private static final int MAX_DIRECTION_ATTEMPTS = 8;

    // State
    private double currentSpeed = 0;
    private double targetSpeed = BASE_SPEED;
    private Vector currentDirection = null;
    private Vector targetDirection = null;
    private Vector currentVelocity = new Vector(0, 0, 0);
    private int panicTicksRemaining = 0;
    private int ticksInCurrentDirection = 0;
    private FishingLiquidType requiredLiquidType = null;

    // Vertical bob state (for smooth sine wave)
    private double bobPhase = 0;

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
                .duration(80L)
                .interval(1L)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void onStart(@NotNull TaskContext context) {
        floatHookTask.setFrozen(false);
        currentSpeed = 0; // Start from zero for smooth acceleration
        targetSpeed = BASE_SPEED;
        panicTicksRemaining = 0;
        bobPhase = 0;
        requiredLiquidType = floatHookTask.getLiquidType();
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

        // === Initialize directions on first tick ===
        if (currentDirection == null) {
            currentDirection = awayFromPlayer.clone();
            targetDirection = awayFromPlayer.clone();
        }

        ticksInCurrentDirection++;

        // === Determine target direction ===
        double currentSmoothing = DIRECTION_SMOOTHING;

        if (random.nextDouble() < DIRECTION_CHANGE_CHANCE || ticksInCurrentDirection > 15) {
            targetDirection = rotateVectorY(awayFromPlayer, random.nextDouble(-DIRECTION_WOBBLE_ANGLE, DIRECTION_WOBBLE_ANGLE));
            ticksInCurrentDirection = 0;
        }

        // === Handle panic bursts ===
        if (panicTicksRemaining > 0) {
            panicTicksRemaining--;
            targetSpeed = Math.min(MAX_SPEED, BASE_SPEED * PANIC_SPEED_MULTIPLIER);
            currentSmoothing = PANIC_DIRECTION_SMOOTHING; // Turn faster during panic
        } else if (random.nextDouble() < PANIC_BURST_CHANCE) {
            panicTicksRemaining = PANIC_BURST_DURATION;
            targetDirection = rotateVectorY(awayFromPlayer, random.nextDouble(-Math.PI / 3, Math.PI / 3));
            currentSmoothing = PANIC_DIRECTION_SMOOTHING;
        } else {
            targetSpeed = BASE_SPEED + random.nextDouble(-0.015, 0.015);
            targetSpeed = clamp(targetSpeed, MIN_SPEED, MAX_SPEED);
        }

        // === Smoothly interpolate direction ===
        currentDirection = lerpDirection(currentDirection, targetDirection, currentSmoothing);

        // === Smoothly interpolate speed ===
        currentSpeed = lerp(currentSpeed, targetSpeed, SPEED_SMOOTHING);

        // === Apply subtle per-tick micro-wobble (very small for organic feel) ===
        Vector wobbledDirection = rotateVectorY(currentDirection, random.nextDouble(-0.03, 0.03));
        wobbledDirection.normalize();

        // === Build intended velocity ===
        Vector intendedVelocity = wobbledDirection.clone().multiply(currentSpeed);

        // === Boundary-aware movement ===
        Vector finalMovement = findValidMovement(carrierLoc, intendedVelocity, random);

        if (finalMovement == null) {
            // Stuck - just do smooth bobbing in place
            bobPhase += 0.4;
            double verticalOffset = Math.sin(bobPhase) * VERTICAL_BOB_AMPLITUDE;
            double baseY = floatHookTask.getCarrier().getLocation().getY();
            carrierLoc.setY(baseY + verticalOffset);
            floatHookTask.getCarrier().teleport(carrierLoc, TeleportFlag.EntityState.RETAIN_PASSENGERS);
            return;
        }

        // === Smooth velocity transition (momentum) ===
        currentVelocity = lerpVector(currentVelocity, finalMovement, 0.3);

        // === Smooth vertical bobbing ===
        bobPhase += 0.4;
        double verticalOffset = Math.sin(bobPhase) * VERTICAL_BOB_AMPLITUDE;

        // Add eased vertical component to velocity
        double currentY = currentVelocity.getY();
        double targetY = verticalOffset * 0.5; // Scale down for subtlety
        currentVelocity.setY(lerp(currentY, targetY, 0.2));

        // === Apply movement ===
        carrierLoc.add(currentVelocity);

        // Keep Y relatively stable around water surface with gentle bob
        double baseY = floatHookTask.getCarrier().getLocation().getY();
        double targetSurfaceY = baseY + verticalOffset;
        carrierLoc.setY(lerp(carrierLoc.getY(), targetSurfaceY, 0.3));

        floatHookTask.getCarrier().teleport(carrierLoc, TeleportFlag.EntityState.RETAIN_PASSENGERS);
    }

    /**
     * Attempts to find a movement vector that keeps the fish in liquid.
     * Updates direction smoothly when boundary is hit.
     */
    private @Nullable Vector findValidMovement(@NotNull Location origin,
                                               @NotNull Vector preferredVelocity,
                                               @NotNull ThreadLocalRandom random) {
        if (isValidDestination(origin, preferredVelocity)) {
            return preferredVelocity;
        }

        // Boundary hit - find alternative and smoothly redirect
        double[] angleOffsets = {
                Math.PI / 4,
                -Math.PI / 4,
                Math.PI / 2,
                -Math.PI / 2,
                3 * Math.PI / 4,
                -3 * Math.PI / 4,
                Math.PI
        };

        for (double angleOffset : angleOffsets) {
            double jitteredAngle = angleOffset + random.nextDouble(-0.15, 0.15);
            Vector alternativeDir = rotateVectorY(preferredVelocity, jitteredAngle);
            alternativeDir.normalize().multiply(currentSpeed);

            if (isValidDestination(origin, alternativeDir)) {
                // Smoothly update target direction rather than snapping
                targetDirection = alternativeDir.clone().normalize();
                currentDirection = lerpDirection(currentDirection, targetDirection, BOUNDARY_SMOOTHING);
                ticksInCurrentDirection = 0;

                // Return smoothed velocity toward new direction
                return currentDirection.clone().multiply(currentSpeed);
            }
        }

        return null;
    }

    private boolean isValidDestination(@NotNull Location origin, @NotNull Vector movement) {
        Location immediateCheck = origin.clone().add(movement);
        Location lookaheadCheck = origin.clone().add(movement.clone().normalize().multiply(LOOKAHEAD_DISTANCE));
        return isInRequiredLiquid(immediateCheck) && isInRequiredLiquid(lookaheadCheck);
    }

    private boolean isInRequiredLiquid(@NotNull Location location) {
        if (requiredLiquidType == null) {
            return FishingLiquidType.fromBlock(location.getBlock()) != null;
        }
        FishingLiquidType liquidAtLocation = FishingLiquidType.fromBlock(location.getBlock());
        return liquidAtLocation == requiredLiquidType;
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

    private Vector lerpVector(Vector a, Vector b, double t) {
        return new Vector(
                lerp(a.getX(), b.getX(), t),
                lerp(a.getY(), b.getY(), t),
                lerp(a.getZ(), b.getZ(), t)
        );
    }

    /**
     * Spherical-ish lerp for directions on XZ plane.
     * Interpolates the angle rather than the components for smoother turns.
     */
    private Vector lerpDirection(Vector current, Vector target, double t) {
        double currentAngle = Math.atan2(current.getZ(), current.getX());
        double targetAngle = Math.atan2(target.getZ(), target.getX());

        // Handle angle wrapping (take shortest path)
        double delta = targetAngle - currentAngle;
        if (delta > Math.PI) delta -= 2 * Math.PI;
        if (delta < -Math.PI) delta += 2 * Math.PI;

        double newAngle = currentAngle + delta * t;
        return new Vector(Math.cos(newAngle), 0, Math.sin(newAngle));
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}