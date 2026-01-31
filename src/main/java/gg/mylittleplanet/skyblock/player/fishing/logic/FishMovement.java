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

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

@Getter
public class FishMovement {

    // === TUNING (reduced from 20+ to essentials) ===
    private static final double BASE_SPEED = 0.06;
    private static final double MAX_SPEED = 0.18;
    private static final double FLEE_RADIUS = 8.0;
    private static final double CRITICAL_RADIUS = 4.0;
    private static final double BOUNDARY_SENSE_RADIUS = 1.2;
    private static final double SMOOTHING = 0.15;
    private static final double BOB_AMPLITUDE = 0.015;
    private static final double BOB_SPEED = 0.4;

    // === MINIMAL STATE ===
    private Vector velocity = new Vector();
    private double bobPhase = 0;
    private long elapsedTicks = 0;
    @Setter private long maxDuration = 2000L;
    @Getter private int successfulReelCount = 0;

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
        if (++elapsedTicks >= maxDuration) return false;

        Location loc = carrier.getLocation();
        Vector toPlayer = player.getEyeLocation().toVector().subtract(loc.toVector());
        double distToPlayer = toPlayer.setY(0).length();

        // === CALCULATE STEERING INFLUENCES ===
        Vector steer = new Vector();

        // 1. Flee influence (stronger when closer)
        if (distToPlayer > 0.01) {
            double fleeUrgency = computeFleeUrgency(distToPlayer);
            Vector flee = toPlayer.clone().normalize().multiply(-fleeUrgency);
            steer.add(flee);
        }

        // 2. Wander influence (adds organic randomness)
        Vector wander = randomDirection().multiply(0.3);
        steer.add(wander);

        // 3. Boundary avoidance (steers away from edges proactively)
        Vector boundaryAvoid = computeBoundaryAvoidance(loc);
        steer.add(boundaryAvoid);

        // === NORMALIZE & APPLY SPEED ===
        if (steer.lengthSquared() > 0.0001) {
            steer.normalize();
        } else {
            steer = velocity.lengthSquared() > 0 ? velocity.clone().normalize() : randomDirection();
        }

        double speed = computeSpeed(distToPlayer);
        Vector targetVelocity = steer.multiply(speed);

        // === SMOOTH VELOCITY TRANSITION ===
        velocity = lerp(velocity, targetVelocity, SMOOTHING);

        // === APPLY VERTICAL BOB ===
        bobPhase += BOB_SPEED;
        velocity.setY(Math.sin(bobPhase) * BOB_AMPLITUDE);

        // === VALIDATE & MOVE ===
        Location destination = loc.clone().add(velocity);
        if (isValidLiquid(destination)) {
            carrier.teleport(destination, TeleportFlag.EntityState.RETAIN_PASSENGERS);
        } else {
            // Slide along boundary instead of stopping
            Vector slideVelocity = findSlideVector(loc, velocity);
            if (slideVelocity != null) {
                carrier.teleport(loc.clone().add(slideVelocity), TeleportFlag.EntityState.RETAIN_PASSENGERS);
                velocity = slideVelocity;
            }
            // If no slide possible, fish just bobs in place (velocity stays for next tick)
        }

        return true;
    }

    /**
     * Pull fish toward player - returns true if successful.
     */
    public boolean pullCloser(@NotNull Player player, double amount) {
        Location loc = carrier.getLocation();
        Vector toPlayer = player.getEyeLocation().toVector().subtract(loc.toVector()).setY(0);

        if (toPlayer.lengthSquared() < 0.01) return false;

        Vector pull = toPlayer.normalize().multiply(amount);
        Location dest = loc.clone().add(pull);

        if (isValidLiquid(dest)) {
            carrier.teleport(dest, TeleportFlag.EntityState.RETAIN_PASSENGERS);
            velocity = lerp(velocity, pull, 0.5);
            successfulReelCount++;
            return true;
        }

        // Try half pull
        pull.multiply(0.5);
        dest = loc.clone().add(pull);
        if (isValidLiquid(dest)) {
            carrier.teleport(dest, TeleportFlag.EntityState.RETAIN_PASSENGERS);
            velocity = lerp(velocity, pull, 0.5);
            successfulReelCount++;
            return true;
        }

        return false;
    }

    // === STEERING COMPUTATIONS ===

    private double computeFleeUrgency(double distance) {
        if (distance < CRITICAL_RADIUS) {
            return 2.5; // Desperate flee
        } else if (distance < FLEE_RADIUS) {
            return 1.0 + (FLEE_RADIUS - distance) / FLEE_RADIUS; // Gradual urgency
        }
        return 0.3; // Mild preference to stay away
    }

    private double computeSpeed(double distToPlayer) {
        double urgencyMultiplier = distToPlayer < CRITICAL_RADIUS ? 2.5 :
                distToPlayer < FLEE_RADIUS ? 1.5 : 1.0;
        double speed = BASE_SPEED * urgencyMultiplier;
        speed += random.nextDouble(-0.01, 0.01); // Micro variance
        return Math.min(speed, MAX_SPEED);
    }

    private Vector computeBoundaryAvoidance(Location loc) {
        Vector avoidance = new Vector();
        int samples = 6;

        for (int i = 0; i < samples; i++) {
            double angle = (2 * Math.PI * i) / samples;
            double probeX = Math.cos(angle) * BOUNDARY_SENSE_RADIUS;
            double probeZ = Math.sin(angle) * BOUNDARY_SENSE_RADIUS;

            Location probe = loc.clone().add(probeX, 0, probeZ);
            if (!isValidLiquid(probe)) {
                // Push away from this direction
                avoidance.add(new Vector(-probeX, 0, -probeZ).normalize().multiply(1.5));
            }
        }

        return avoidance;
    }

    private Vector findSlideVector(Location origin, Vector blocked) {
        // Try perpendicular directions
        Vector left = rotateY(blocked, Math.PI / 2).normalize().multiply(blocked.length() * 0.7);
        Vector right = rotateY(blocked, -Math.PI / 2).normalize().multiply(blocked.length() * 0.7);

        if (isValidLiquid(origin.clone().add(left))) return left;
        if (isValidLiquid(origin.clone().add(right))) return right;

        // Try angled slides
        for (double angle : new double[]{Math.PI / 4, -Math.PI / 4, 3 * Math.PI / 4, -3 * Math.PI / 4}) {
            Vector slide = rotateY(blocked, angle).normalize().multiply(blocked.length() * 0.5);
            if (isValidLiquid(origin.clone().add(slide))) return slide;
        }

        return null;
    }

    // === UTILITIES ===

    private boolean isValidLiquid(Location loc) {
        return FishingLiquidType.fromBlock(loc.getBlock()) == liquidTypeSupplier.get();
    }

    private Vector randomDirection() {
        double angle = random.nextDouble() * 2 * Math.PI;
        return new Vector(Math.cos(angle), 0, Math.sin(angle));
    }

    private Vector rotateY(Vector v, double radians) {
        double cos = Math.cos(radians), sin = Math.sin(radians);
        return new Vector(v.getX() * cos - v.getZ() * sin, v.getY(), v.getX() * sin + v.getZ() * cos);
    }

    private Vector lerp(Vector a, Vector b, double t) {
        return new Vector(
                a.getX() + (b.getX() - a.getX()) * t,
                a.getY() + (b.getY() - a.getY()) * t,
                a.getZ() + (b.getZ() - a.getZ()) * t
        );
    }

    // === PUBLIC ACCESSORS ===

    public boolean hasMinimumReels(int required) { return successfulReelCount >= required; }
    public double getDistanceToPlayer(@NotNull Player player) { return carrier.getLocation().distance(player.getLocation()); }
    public long getRemainingTicks() { return Math.max(0, maxDuration - elapsedTicks); }
    public boolean isActive() { return elapsedTicks < maxDuration; }

    public void reset() {
        velocity = new Vector();
        bobPhase = 0;
        elapsedTicks = 0;
        successfulReelCount = 0;
    }
}