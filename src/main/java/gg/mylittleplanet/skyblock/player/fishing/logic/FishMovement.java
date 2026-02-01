package gg.mylittleplanet.skyblock.player.fishing.logic;

import gg.mylittleplanet.skyblock.player.fishing.FishingLiquidType;
import io.papermc.paper.entity.TeleportFlag;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

@Getter
public class FishMovement {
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

    // Smoothing factors
    private static final double DIRECTION_SMOOTHING = 0.12;
    private static final double SPEED_SMOOTHING = 0.08;
    private static final double PANIC_DIRECTION_SMOOTHING = 0.25;
    private static final double BOUNDARY_SMOOTHING = 0.2;

    // Boundary detection
    private static final double LOOKAHEAD_DISTANCE = 0.5;
    private static final double BOUNDARY_PADDING = 1; // New: minimum distance from edge
    private static final double BOUNDARY_CHECK_INTERVAL = 0.2; // How far apart to check points

    // Skitter settings (edge behavior)
    private static final int MIN_SKITTER_TICKS = 5;
    private static final int MAX_SKITTER_TICKS = 15;


    // Movement state
    private double currentSpeed = 0;
    private double targetSpeed = BASE_SPEED;
    private Vector currentDirection = null;
    private Vector targetDirection = null;
    private Vector currentVelocity = new Vector(0, 0, 0);
    private int panicTicksRemaining = 0;
    private int ticksInCurrentDirection = 0;
    private double bobPhase = 0;

    // Skitter state (for edge movement)+
    private int skitterTicksRemaining = 0;
    private Vector skitterDirection = null;

    // Duration tracking
    private long elapsedTicks = 0;
    @Setter
    // FIXME bring back to 200
    //  and probably make this not here, as we don't need it. This should just be tickable for as long as needed
    private long maxDuration = 2000L;

    // Catch requirements
    @Getter
    private int successfulReelCount = 0;
    private static final double FLEE_URGENCY_CLOSE = 8.0;  // Distance at which fish panics more
    private static final double FLEE_URGENCY_CRITICAL = 4.0; // Distance at which fish desperately flees

    // Dependencies (provided)
    private final @NotNull Entity carrier;
    private final @NotNull Supplier<FishingLiquidType> liquidTypeSupplier;

    public FishMovement(@NotNull Entity carrier,
                        @NotNull Supplier<FishingLiquidType> liquidTypeSupplier) {
        this.carrier = carrier;
        this.liquidTypeSupplier = liquidTypeSupplier;
    }

    /**
     * Ticks fish movement. Call once per game tick.
     * @return true if still active, false if duration exceeded
     */
    public boolean tick(@NotNull Player player) {
        elapsedTicks++;
        // FIXME move the ticks elsewhere, to the task!
        if (elapsedTicks >= maxDuration) {
            return false;
        }

        final ThreadLocalRandom random = ThreadLocalRandom.current();
        final Location carrierLoc = carrier.getLocation().clone();
        final Location playerEye = player.getEyeLocation();

        // Compute "away from player" base direction
        Vector awayFromPlayer = carrierLoc.toVector().subtract(playerEye.toVector());
        double distanceToPlayer = awayFromPlayer.length();

        if (awayFromPlayer.lengthSquared() < 0.001) {
            awayFromPlayer = playerEye.getDirection().multiply(-1);
        }
        awayFromPlayer.setY(0).normalize();

        // Initialize directions on first tick
        if (currentDirection == null) {
            currentDirection = awayFromPlayer.clone();
            targetDirection = awayFromPlayer.clone();
        }

        ticksInCurrentDirection++;

        // If we're in skitter mode, continue that before normal AI
        if (skitterTicksRemaining > 0 && skitterDirection != null) {
            skitterTicksRemaining--;
            applySkitterMovement(carrierLoc, random);
            return true;
        }

        // === FLEE BEHAVIOR BASED ON PLAYER PROXIMITY ===
        double currentSmoothing = DIRECTION_SMOOTHING;
        double speedMultiplier = 1.0;
        double fleeWeight = 0.3; // How much the fish prioritizes fleeing vs random movement

        if (distanceToPlayer < FLEE_URGENCY_CRITICAL) {
            // Critical distance - desperate flee
            speedMultiplier = PANIC_SPEED_MULTIPLIER;
            fleeWeight = 0.95;
            currentSmoothing = PANIC_DIRECTION_SMOOTHING;

            // Force flee direction with slight randomness
            targetDirection = rotateVectorY(awayFromPlayer, random.nextDouble(-0.2, 0.2));

        } else if (distanceToPlayer < FLEE_URGENCY_CLOSE) {
            // Getting close - urgent flee
            speedMultiplier = 1.5 + (1.0 - distanceToPlayer / FLEE_URGENCY_CLOSE);
            fleeWeight = 0.7;
            currentSmoothing = PANIC_DIRECTION_SMOOTHING * 0.7;

            // Bias heavily toward away direction
            if (random.nextDouble() < fleeWeight || ticksInCurrentDirection > 10) {
                targetDirection = rotateVectorY(awayFromPlayer, random.nextDouble(-0.4, 0.4));
                ticksInCurrentDirection = 0;
            }

        } else {
            // Normal behavior - still prefers to move away but with more randomness
            if (random.nextDouble() < DIRECTION_CHANGE_CHANCE || ticksInCurrentDirection > 15) {
                // Blend between away direction and random wandering
                if (random.nextDouble() < fleeWeight) {
                    targetDirection = rotateVectorY(awayFromPlayer, random.nextDouble(-DIRECTION_WOBBLE_ANGLE, DIRECTION_WOBBLE_ANGLE));
                } else {
                    // Occasional perpendicular movement for variety
                    double angle = random.nextBoolean() ? Math.PI / 2 : -Math.PI / 2;
                    targetDirection = rotateVectorY(awayFromPlayer, angle + random.nextDouble(-0.5, 0.5));
                }
                ticksInCurrentDirection = 0;
            }
        }

        // Handle panic bursts (random sudden escapes)
        if (panicTicksRemaining > 0) {
            panicTicksRemaining--;
            speedMultiplier = Math.max(speedMultiplier, PANIC_SPEED_MULTIPLIER);
            currentSmoothing = PANIC_DIRECTION_SMOOTHING;
        } else if (random.nextDouble() < PANIC_BURST_CHANCE) {
            panicTicksRemaining = PANIC_BURST_DURATION;
            targetDirection = rotateVectorY(awayFromPlayer, random.nextDouble(-Math.PI / 3, Math.PI / 3));
            currentSmoothing = PANIC_DIRECTION_SMOOTHING;
        }

        // Calculate target speed
        targetSpeed = BASE_SPEED * speedMultiplier + random.nextDouble(-0.01, 0.01);
        targetSpeed = clamp(targetSpeed, MIN_SPEED, MAX_SPEED);

        // Smoothly interpolate direction and speed
        currentDirection = lerpDirection(currentDirection, targetDirection, currentSmoothing);
        currentSpeed = lerp(currentSpeed, targetSpeed, SPEED_SMOOTHING);

        // Apply micro-wobble
        Vector wobbledDirection = rotateVectorY(currentDirection, random.nextDouble(-0.03, 0.03));
        wobbledDirection.normalize();

        // Build intended velocity
        Vector intendedVelocity = wobbledDirection.clone().multiply(currentSpeed);

        // Boundary-aware movement
        Vector finalMovement = findValidMovement(carrierLoc, intendedVelocity, random);
        if (finalMovement == null) {
            if (tryStartSkitter(carrierLoc, random)) {
                applySkitterMovement(carrierLoc, random);
                return true;
            }
            applyBobOnly(carrierLoc);
            return true;
        }

        // Smooth velocity transition (momentum)
        currentVelocity = lerpVector(currentVelocity, finalMovement, 0.3);

        // Smooth vertical bobbing
        bobPhase += 0.4;
        double verticalOffset = Math.sin(bobPhase) * VERTICAL_BOB_AMPLITUDE;
        double currentY = currentVelocity.getY();
        double targetY = verticalOffset * 0.5;
        currentVelocity.setY(lerp(currentY, targetY, 0.2));

        // Apply movement
        carrierLoc.add(currentVelocity);
        double baseY = carrier.getLocation().getY();
        double targetSurfaceY = baseY + verticalOffset;
        carrierLoc.setY(lerp(carrierLoc.getY(), targetSurfaceY, 0.3));

        carrier.teleport(carrierLoc, TeleportFlag.EntityState.RETAIN_PASSENGERS);
        return true;
    }

    /**
     * Pulls the fish closer to the player by a given amount.
     */
    /**
     * Pulls the fish closer to the player by a given amount.
     * Returns true if the pull was successful.
     */
    public boolean pullCloser(@NotNull Player player, double amount) {
        final Location carrierLoc = carrier.getLocation().clone();
        final Location playerLoc = player.getEyeLocation();
        final Vector towardPlayer = playerLoc.toVector().subtract(carrierLoc.toVector());

        if (towardPlayer.lengthSquared() < 0.01) return false;

        towardPlayer.setY(0).normalize();

        Vector pullMovement = towardPlayer.clone().multiply(amount);

        if (isValidDestination(carrierLoc, pullMovement)) {
            carrierLoc.add(pullMovement);
            carrier.teleport(carrierLoc, TeleportFlag.EntityState.RETAIN_PASSENGERS);
            currentVelocity = lerpVector(currentVelocity, pullMovement, 0.5);
            successfulReelCount++;

            skitterTicksRemaining = 0;
            skitterDirection = null;
            panicTicksRemaining = Math.max(0, panicTicksRemaining - 3);
            targetDirection = lerpDirection(targetDirection, towardPlayer, 0.3);
            return true;
        } else {
            Vector reducedPull = pullMovement.clone().multiply(0.5);
            if (isValidDestination(carrierLoc, reducedPull)) {
                carrierLoc.add(reducedPull);
                carrier.teleport(carrierLoc, TeleportFlag.EntityState.RETAIN_PASSENGERS);
                currentVelocity = lerpVector(currentVelocity, reducedPull, 0.5);
                successfulReelCount++;

                skitterTicksRemaining = 0;
                skitterDirection = null;
                return true;
            }
        }
        return false;
    }

    /**
     * Returns whether the player has reeled at least the minimum required times.
     */
    public boolean hasMinimumReels(int minimumRequired) {
        return successfulReelCount >= minimumRequired;
    }

    /**
     * Returns distance from fish carrier to player.
     */
    public double getDistanceToPlayer(@NotNull Player player) {
        return carrier.getLocation().distance(player.getLocation());
    }

    /**
     * Returns remaining ticks before duration ends.
     */
    public long getRemainingTicks() {
        return Math.max(0, maxDuration - elapsedTicks);
    }

    /**
     * Checks if the fish movement is still within its allowed duration.
     */
    public boolean isActive() {
        return elapsedTicks < maxDuration;
    }

    /**
     * Resets all movement state (call at start of minigame).
     */
    public void reset() {
        currentSpeed = 0;
        targetSpeed = BASE_SPEED;
        currentDirection = null;
        targetDirection = null;
        currentVelocity = new Vector(0, 0, 0);
        panicTicksRemaining = 0;
        ticksInCurrentDirection = 0;
        bobPhase = 0;
        elapsedTicks = 0;
        skitterTicksRemaining = 0;
        skitterDirection = null;
        successfulReelCount = 0;
    }

    // ==================== Skitter (Edge) Logic ====================

    private boolean tryStartSkitter(@NotNull Location origin, @NotNull ThreadLocalRandom random) {
        Vector tangentLeft = rotateVectorY(currentDirection, Math.PI / 2).normalize();
        Vector tangentRight = rotateVectorY(currentDirection, -Math.PI / 2).normalize();

        boolean canMoveLeft = isValidDestination(origin, tangentLeft.clone().multiply(currentSpeed));
        boolean canMoveRight = isValidDestination(origin, tangentRight.clone().multiply(currentSpeed));

        if (!canMoveLeft && !canMoveRight) {
            return false;
        }

        if (canMoveLeft && canMoveRight) {
            skitterDirection = random.nextBoolean() ? tangentLeft : tangentRight;
        } else {
            skitterDirection = canMoveLeft ? tangentLeft : tangentRight;
        }

        skitterTicksRemaining = random.nextInt(MIN_SKITTER_TICKS, MAX_SKITTER_TICKS + 1);
        return true;
    }

    private void applySkitterMovement(@NotNull Location carrierLoc, @NotNull ThreadLocalRandom random) {
        // Validate skitter direction is still good
        if (!isValidDestination(carrierLoc, skitterDirection.clone().multiply(currentSpeed))) {
            // Try to flip direction
            Vector flipped = skitterDirection.clone().multiply(-1);
            if (isValidDestination(carrierLoc, flipped.clone().multiply(currentSpeed))) {
                skitterDirection = flipped;
            } else {
                // Can't skitter anymore, just bob
                skitterTicksRemaining = 0;
                skitterDirection = null;
                applyBobOnly(carrierLoc);
                return;
            }
        }

        // Apply skitter movement with slight randomness
        currentDirection = lerpDirection(currentDirection, skitterDirection, 0.3);
        Vector skitterVelocity = currentDirection.clone().multiply(currentSpeed * 0.8);

        // Add subtle wobble
        skitterVelocity = rotateVectorY(skitterVelocity, random.nextDouble(-0.05, 0.05));

        currentVelocity = lerpVector(currentVelocity, skitterVelocity, 0.4);

        // Bobbing
        bobPhase += 0.5;
        double verticalOffset = Math.sin(bobPhase) * VERTICAL_BOB_AMPLITUDE * 1.5;
        currentVelocity.setY(lerp(currentVelocity.getY(), verticalOffset, 0.3));

        carrierLoc.add(currentVelocity);
        carrier.teleport(carrierLoc, TeleportFlag.EntityState.RETAIN_PASSENGERS);
    }

    private void applyBobOnly(@NotNull Location carrierLoc) {
        bobPhase += 0.4;
        double verticalOffset = Math.sin(bobPhase) * VERTICAL_BOB_AMPLITUDE;
        double baseY = carrier.getLocation().getY();
        double proposedY = baseY + verticalOffset;

        // Validate before applying
        Location check = carrierLoc.clone();
        check.setY(proposedY);
        if (isInRequiredLiquid(check)) {
            carrierLoc.setY(proposedY);
        }

        carrier.teleport(carrierLoc, TeleportFlag.EntityState.RETAIN_PASSENGERS);
    }

    // ==================== Movement Helpers ====================

    private @Nullable Vector findValidMovement(@NotNull Location origin,
                                               @NotNull Vector preferredVelocity,
                                               @NotNull ThreadLocalRandom random) {
        if (isValidDestination(origin, preferredVelocity)) {
            return preferredVelocity;
        }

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
                targetDirection = alternativeDir.clone().normalize();
                currentDirection = lerpDirection(currentDirection, targetDirection, BOUNDARY_SMOOTHING);
                ticksInCurrentDirection = 0;
                return currentDirection.clone().multiply(currentSpeed);
            }
        }

        return null;
    }

    private boolean isValidDestination(@NotNull Location origin, @NotNull Vector movement) {
        Location destination = origin.clone().add(movement);

        // Check the destination itself
        if (!isInRequiredLiquid(destination)) {
            return false;
        }

        // Check lookahead (momentum)
        Location lookahead = origin.clone().add(movement.clone().normalize().multiply(LOOKAHEAD_DISTANCE));
        if (!isInRequiredLiquid(lookahead)) {
            return false;
        }

        // NEW: Only check padding in the DIRECTION of movement
        // This prevents moving toward edges but ALLOWS escaping from edges
        Vector moveDir = movement.clone().normalize();
        Location forwardPadding = destination.clone().add(
                moveDir.getX() * BOUNDARY_PADDING,
                0,
                moveDir.getZ() * BOUNDARY_PADDING
        );

        if (!isInRequiredLiquid(forwardPadding)) {
            return false;
        }

        // Optional: Check perpendicular directions with reduced strictness
        Vector perpLeft = rotateVectorY(moveDir, Math.PI / 2);
        Vector perpRight = rotateVectorY(moveDir, -Math.PI / 2);

        double reducedPadding = BOUNDARY_PADDING * 0.5; // Less strict for sides
        Location leftCheck = destination.clone().add(perpLeft.getX() * reducedPadding, 0, perpLeft.getZ() * reducedPadding);
        Location rightCheck = destination.clone().add(perpRight.getX() * reducedPadding, 0, perpRight.getZ() * reducedPadding);

        // Only fail if BOTH sides are blocked (allows sliding along edges)
        if (!isInRequiredLiquid(leftCheck) && !isInRequiredLiquid(rightCheck)) {
            return false;
        }

        return true;
    }

    private boolean isInRequiredLiquid(@NotNull Location location) {
        FishingLiquidType atLocation = FishingLiquidType.fromBlock(location.getBlock());
        return atLocation == liquidTypeSupplier.get();
    }

    // ==================== Math Utilities ====================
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

    private Vector lerpDirection(Vector current, Vector target, double t) {
        double currentAngle = Math.atan2(current.getZ(), current.getX());
        double targetAngle = Math.atan2(target.getZ(), target.getX());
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