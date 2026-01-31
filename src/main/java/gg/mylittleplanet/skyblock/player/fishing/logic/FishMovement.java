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

    // === SPEED & MOVEMENT ===
    private static final double BASE_SPEED = 0.06;
    private static final double MAX_SPEED = 0.18;
    private static final double SMOOTHING_FACTOR = 0.15;

    // === FLEE BEHAVIOR ===
    private static final double FLEE_RADIUS = 8.0;
    private static final double CRITICAL_RADIUS = 4.0;
    private static final double DESPERATE_FLEE_MULTIPLIER = 2.5;
    private static final double URGENT_FLEE_MULTIPLIER = 1.5;
    private static final double MILD_FLEE_MULTIPLIER = 0.3;

    // === WANDER BEHAVIOR ===
    private static final double WANDER_STRENGTH = 0.3;

    // === BOUNDARY AVOIDANCE ===
    private static final double BOUNDARY_SENSE_RADIUS = 1.2;
    private static final double BOUNDARY_PUSH_STRENGTH = 1.5;
    private static final int BOUNDARY_CACHE_TICKS = 3;
    private static final int BOUNDARY_PROBE_SAMPLES = 6;

    // === VERTICAL BOBBING ===
    private static final double BOB_AMPLITUDE = 0.015;
    private static final double BOB_SPEED = 0.4;
    private static final double TWO_PI = 2.0 * Math.PI;

    // === PULL MECHANICS ===
    private static final double PULL_LERP_FACTOR = 0.5;
    private static final double PULL_FALLBACK_MULTIPLIER = 0.5;

    // === SLIDE MECHANICS ===
    private static final double SLIDE_PRIMARY_MULTIPLIER = 0.7;
    private static final double SLIDE_SECONDARY_MULTIPLIER = 0.5;

    // === MINIMUM THRESHOLDS ===
    private static final double MIN_VECTOR_LENGTH_SQ = 0.0001;
    private static final double MIN_DISTANCE_THRESHOLD = 0.01;
    private static final double SPEED_VARIANCE = 0.01;

    // === PRE-COMPUTED BOUNDARY PROBE OFFSETS (cos, sin pairs) ===
    private static final double[][] PROBE_OFFSETS;

    static {
        PROBE_OFFSETS = new double[BOUNDARY_PROBE_SAMPLES][2];
        for (int i = 0; i < BOUNDARY_PROBE_SAMPLES; i++) {
            double angle = (TWO_PI * i) / BOUNDARY_PROBE_SAMPLES;
            PROBE_OFFSETS[i][0] = Math.cos(angle) * BOUNDARY_SENSE_RADIUS;
            PROBE_OFFSETS[i][1] = Math.sin(angle) * BOUNDARY_SENSE_RADIUS;
        }
    }

    // === PRE-COMPUTED SLIDE ANGLES ===
    private static final double[] SLIDE_ANGLES = {
            Math.PI / 2,        // 90° left
            -Math.PI / 2,       // 90° right
            Math.PI / 4,        // 45° left
            -Math.PI / 4,       // 45° right
            3 * Math.PI / 4,    // 135° left
            -3 * Math.PI / 4    // 135° right
    };

    // === REUSABLE VECTOR INSTANCES (reduces GC pressure) ===
    private final Vector tempVec1 = new Vector();
    private final Vector tempVec2 = new Vector();
    private final Vector steerVec = new Vector();
    private final Vector cachedBoundaryAvoidance = new Vector();

    // === MUTABLE STATE ===
    private final Vector velocity = new Vector();
    private double bobPhase = 0;
    private long elapsedTicks = 0;
    private long lastBoundaryCheckTick = -BOUNDARY_CACHE_TICKS;

    @Setter
    private long maxDuration = 2000L;

    @Getter
    private int successfulReelCount = 0;

    // === DEPENDENCIES ===
    private final @NotNull Entity carrier;
    private final @NotNull Supplier<FishingLiquidType> liquidTypeSupplier;
    private final ThreadLocalRandom random = ThreadLocalRandom.current();

    public FishMovement(@NotNull Entity carrier,
                        @NotNull Supplier<FishingLiquidType> liquidTypeSupplier) {
        this.carrier = carrier;
        this.liquidTypeSupplier = liquidTypeSupplier;
    }

    /**
     * Core tick - returns false when duration exceeded.
     */
    public boolean tick(@NotNull Player player) {
        if (++elapsedTicks >= maxDuration) {
            return false;
        }

        Location loc = carrier.getLocation();
        Location playerEye = player.getEyeLocation();

        // Calculate horizontal distance to player using reusable vector
        tempVec1.setX(playerEye.getX() - loc.getX())
                .setY(0)
                .setZ(playerEye.getZ() - loc.getZ());

        double distToPlayerSq = tempVec1.lengthSquared();
        double distToPlayer = Math.sqrt(distToPlayerSq);

        // Reset steering vector
        steerVec.setX(0).setY(0).setZ(0);

        // 1. Flee influence (stronger when closer)
        if (distToPlayer > MIN_DISTANCE_THRESHOLD) {
            double fleeUrgency = computeFleeUrgency(distToPlayer);
            // Normalize tempVec1 in place and apply flee (negative direction)
            double invDist = 1.0 / distToPlayer;
            steerVec.setX(-tempVec1.getX() * invDist * fleeUrgency)
                    .setZ(-tempVec1.getZ() * invDist * fleeUrgency);
        }

        // 2. Wander influence (adds organic randomness)
        double wanderAngle = random.nextDouble() * TWO_PI;
        steerVec.setX(steerVec.getX() + Math.cos(wanderAngle) * WANDER_STRENGTH)
                .setZ(steerVec.getZ() + Math.sin(wanderAngle) * WANDER_STRENGTH);

        // 3. Boundary avoidance (cached, recalculates every N ticks)
        updateBoundaryAvoidanceIfNeeded(loc);
        steerVec.add(cachedBoundaryAvoidance);

        // Normalize steering or fallback
        double steerLengthSq = steerVec.lengthSquared();
        if (steerLengthSq > MIN_VECTOR_LENGTH_SQ) {
            double invLen = 1.0 / Math.sqrt(steerLengthSq);
            steerVec.multiply(invLen);
        } else if (velocity.lengthSquared() > MIN_VECTOR_LENGTH_SQ) {
            copyNormalized(velocity, steerVec);
        } else {
            setRandomDirection(steerVec);
        }

        // Apply speed
        double speed = computeSpeed(distToPlayer);
        steerVec.multiply(speed);

        // Smooth velocity transition (in-place lerp)
        lerpInPlace(velocity, steerVec, SMOOTHING_FACTOR);

        // Apply vertical bob with phase wrapping
        bobPhase = (bobPhase + BOB_SPEED) % TWO_PI;
        velocity.setY(Math.sin(bobPhase) * BOB_AMPLITUDE);

        // Validate and move
        Location destination = loc.clone().add(velocity);
        if (isValidLiquid(destination)) {
            carrier.teleport(destination, TeleportFlag.EntityState.RETAIN_PASSENGERS);
        } else {
            // Attempt slide along boundary
            Vector slideVelocity = findSlideVector(loc, velocity);
            if (slideVelocity != null) {
                carrier.teleport(loc.clone().add(slideVelocity), TeleportFlag.EntityState.RETAIN_PASSENGERS);
                velocity.copy(slideVelocity);
            }
            // If no slide possible, fish bobs in place
        }

        return true;
    }

    /**
     * Pull fish toward player - returns true if successful.
     */
    public boolean pullCloser(@NotNull Player player, double amount) {
        Location loc = carrier.getLocation();
        Location playerEye = player.getEyeLocation();

        // Calculate horizontal pull direction using reusable vector
        tempVec1.setX(playerEye.getX() - loc.getX())
                .setY(0)
                .setZ(playerEye.getZ() - loc.getZ());

        double distSq = tempVec1.lengthSquared();
        if (distSq < MIN_DISTANCE_THRESHOLD * MIN_DISTANCE_THRESHOLD) {
            return false;
        }

        // Normalize and apply pull amount
        double invDist = 1.0 / Math.sqrt(distSq);
        tempVec1.setX(tempVec1.getX() * invDist * amount)
                .setZ(tempVec1.getZ() * invDist * amount);

        Location dest = loc.clone().add(tempVec1);
        if (isValidLiquid(dest)) {
            carrier.teleport(dest, TeleportFlag.EntityState.RETAIN_PASSENGERS);
            lerpInPlace(velocity, tempVec1, PULL_LERP_FACTOR);
            successfulReelCount++;
            return true;
        }

        // Try half pull
        tempVec1.multiply(PULL_FALLBACK_MULTIPLIER);
        dest = loc.clone().add(tempVec1);
        if (isValidLiquid(dest)) {
            carrier.teleport(dest, TeleportFlag.EntityState.RETAIN_PASSENGERS);
            lerpInPlace(velocity, tempVec1, PULL_LERP_FACTOR);
            successfulReelCount++;
            return true;
        }

        return false;
    }

    // === STEERING COMPUTATIONS ===

    private double computeFleeUrgency(double distance) {
        if (distance < CRITICAL_RADIUS) {
            return DESPERATE_FLEE_MULTIPLIER;
        } else if (distance < FLEE_RADIUS) {
            return 1.0 + (FLEE_RADIUS - distance) / FLEE_RADIUS;
        }
        return MILD_FLEE_MULTIPLIER;
    }

    private double computeSpeed(double distToPlayer) {
        double urgencyMultiplier;
        if (distToPlayer < CRITICAL_RADIUS) {
            urgencyMultiplier = DESPERATE_FLEE_MULTIPLIER;
        } else if (distToPlayer < FLEE_RADIUS) {
            urgencyMultiplier = URGENT_FLEE_MULTIPLIER;
        } else {
            urgencyMultiplier = 1.0;
        }

        double speed = BASE_SPEED * urgencyMultiplier;
        speed += random.nextDouble(-SPEED_VARIANCE, SPEED_VARIANCE);
        return Math.min(speed, MAX_SPEED);
    }

    private void updateBoundaryAvoidanceIfNeeded(Location loc) {
        if (elapsedTicks - lastBoundaryCheckTick < BOUNDARY_CACHE_TICKS) {
            return;
        }

        lastBoundaryCheckTick = elapsedTicks;
        cachedBoundaryAvoidance.setX(0).setY(0).setZ(0);

        for (double[] offset : PROBE_OFFSETS) {
            double probeX = offset[0];
            double probeZ = offset[1];

            // Use tempVec2 for probe location to avoid allocation
            Location probe = loc.clone().add(probeX, 0, probeZ);

            if (!isValidLiquid(probe)) {
                // Push away from invalid direction (normalize and scale)
                double invLen = BOUNDARY_PUSH_STRENGTH / BOUNDARY_SENSE_RADIUS;
                cachedBoundaryAvoidance.setX(cachedBoundaryAvoidance.getX() - probeX * invLen)
                        .setZ(cachedBoundaryAvoidance.getZ() - probeZ * invLen);
            }
        }
    }

    @Nullable
    private Vector findSlideVector(Location origin, Vector blocked) {
        double blockedLengthSq = blocked.lengthSquared();
        if (blockedLengthSq < MIN_VECTOR_LENGTH_SQ) {
            return null;
        }

        double blockedLength = Math.sqrt(blockedLengthSq);

        // Try perpendicular directions first (90° rotations)
        for (int i = 0; i < 2; i++) {
            double angle = SLIDE_ANGLES[i];

            rotateYInPlace(blocked, angle, tempVec2);
            normalizeInPlace(tempVec2);
            tempVec2.multiply(blockedLength * SLIDE_PRIMARY_MULTIPLIER);

            if (isValidLiquid(origin.clone().add(tempVec2))) {
                return tempVec2.clone();
            }
        }

        // Try angled slides (45°, 135° variants)
        for (int i = 2; i < SLIDE_ANGLES.length; i++) {
            double angle = SLIDE_ANGLES[i];

            rotateYInPlace(blocked, angle, tempVec2);
            normalizeInPlace(tempVec2);
            tempVec2.multiply(blockedLength * SLIDE_SECONDARY_MULTIPLIER);

            if (isValidLiquid(origin.clone().add(tempVec2))) {
                return tempVec2.clone();
            }
        }

        return null;
    }

    // === UTILITY METHODS ===

    private boolean isValidLiquid(Location loc) {
        return FishingLiquidType.fromBlock(loc.getBlock()) == liquidTypeSupplier.get();
    }

    private void setRandomDirection(Vector target) {
        double angle = random.nextDouble() * TWO_PI;
        target.setX(Math.cos(angle)).setY(0).setZ(Math.sin(angle));
    }

    private void copyNormalized(Vector source, Vector target) {
        double lengthSq = source.lengthSquared();
        if (lengthSq > MIN_VECTOR_LENGTH_SQ) {
            double invLen = 1.0 / Math.sqrt(lengthSq);
            target.setX(source.getX() * invLen)
                    .setY(source.getY() * invLen)
                    .setZ(source.getZ() * invLen);
        } else {
            target.setX(0).setY(0).setZ(0);
        }
    }

    private void normalizeInPlace(Vector v) {
        double lengthSq = v.lengthSquared();
        if (lengthSq > MIN_VECTOR_LENGTH_SQ) {
            double invLen = 1.0 / Math.sqrt(lengthSq);
            v.setX(v.getX() * invLen)
                    .setY(v.getY() * invLen)
                    .setZ(v.getZ() * invLen);
        }
    }

    private void rotateYInPlace(Vector source, double radians, Vector target) {
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        target.setX(source.getX() * cos - source.getZ() * sin)
                .setY(source.getY())
                .setZ(source.getX() * sin + source.getZ() * cos);
    }

    private void lerpInPlace(Vector current, Vector target, double t) {
        double oneMinusT = 1.0 - t;
        current.setX(current.getX() * oneMinusT + target.getX() * t)
                .setY(current.getY() * oneMinusT + target.getY() * t)
                .setZ(current.getZ() * oneMinusT + target.getZ() * t);
    }

    // === PUBLIC ACCESSORS ===

    public boolean hasMinimumReels(int required) {
        return successfulReelCount >= required;
    }

    /**
     * Returns horizontal (XZ plane) distance to player.
     */
    public double getDistanceToPlayer(@NotNull Player player) {
        Location loc = carrier.getLocation();
        Location pLoc = player.getLocation();
        double dx = loc.getX() - pLoc.getX();
        double dz = loc.getZ() - pLoc.getZ();
        return Math.sqrt(dx * dx + dz * dz);
    }

    public long getRemainingTicks() {
        return Math.max(0, maxDuration - elapsedTicks);
    }

    public boolean isActive() {
        return elapsedTicks < maxDuration;
    }

    public void reset() {
        velocity.setX(0).setY(0).setZ(0);
        cachedBoundaryAvoidance.setX(0).setY(0).setZ(0);
        bobPhase = 0;
        elapsedTicks = 0;
        lastBoundaryCheckTick = -BOUNDARY_CACHE_TICKS;
        successfulReelCount = 0;
    }
}