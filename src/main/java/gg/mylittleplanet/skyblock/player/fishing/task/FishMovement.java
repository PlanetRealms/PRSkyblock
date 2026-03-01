package gg.mylittleplanet.skyblock.player.fishing.task;

import gg.mylittleplanet.skyblock.player.fishing.FishingLiquidType;
import io.papermc.paper.entity.TeleportFlag;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

/**
 * Simplified fish movement - one speed, one behavior, no edge-case spaghetti.
 * Duration/stopping is handled externally by the task.
 */
@Getter
public class FishMovement {
    private static final double SPEED = 0.08;
    private static final double DIRECTION_CHANGE_CHANCE = 0.08;
    private static final double WOBBLE_ANGLE = Math.toRadians(25);

    private final @NotNull Entity carrier;
    private final @NotNull Supplier<FishingLiquidType> liquidTypeSupplier;

    private Vector direction = null;

    public FishMovement(@NotNull Entity carrier,
                        @NotNull Supplier<@NotNull FishingLiquidType> liquidTypeSupplier) {
        this.carrier = carrier;
        this.liquidTypeSupplier = liquidTypeSupplier;
    }

    public void tick(@NotNull Player player) {
        final ThreadLocalRandom random = ThreadLocalRandom.current();
        final Location loc = carrier.getLocation().clone();

        if (direction == null || random.nextDouble() < DIRECTION_CHANGE_CHANCE)
            direction = this.pickNewDirection(loc, player, random);

        // Try moving, rotate if blocked
        if (!this.tryMove(loc, direction)) {
            direction = rotateY(direction, Math.PI / 2); // 90° turn
            this.tryMove(loc, direction);
        }
    }

    private boolean tryMove(@NotNull Location loc, @NotNull Vector dir) {
        final Vector movement = dir.clone().multiply(SPEED);
        if (this.isValidMove(loc, movement)) {
            loc.add(movement);
            carrier.teleport(loc, TeleportFlag.EntityState.RETAIN_PASSENGERS);
            return true;
        }
        return false;
    }

    /**
     * Pull fish toward player. Returns true if successful.
     */
    public boolean pullCloser(@NotNull Player player, double amount) {
        final Location loc = carrier.getLocation().clone();
        final Vector toPlayer = player.getLocation().toVector()
                .subtract(loc.toVector())
                .setY(0);

        if (toPlayer.lengthSquared() < 0.01) return false;

        toPlayer.normalize();
        final Vector pullMovement = toPlayer.multiply(amount);

        if (this.isValidMove(loc, pullMovement)) {
            loc.add(pullMovement);
            carrier.teleport(loc, TeleportFlag.EntityState.RETAIN_PASSENGERS);
            return true;
        }
        return false;
    }

    public double getDistanceToPlayer(@NotNull Player player) {
        return carrier.getLocation().distance(player.getLocation());
    }

    public void reset() {
        direction = null;
    }

    private Vector pickNewDirection(@NotNull Location loc,
                                    @NotNull Player player,
                                    @NotNull ThreadLocalRandom random) {
        // Base direction: away from player
        Vector away = loc.toVector()
                .subtract(player.getEyeLocation().toVector())
                .setY(0);

        if (away.lengthSquared() < 0.001)
            away = new Vector(random.nextDouble(-1, 1), 0, random.nextDouble(-1, 1));
        away.normalize();

        // Add some randomness
        return rotateY(away, random.nextDouble(-WOBBLE_ANGLE, WOBBLE_ANGLE));
    }

    private boolean isValidMove(@NotNull Location origin, @NotNull Vector movement) {
        final double distance = movement.length();
        if (distance < 0.001) return true;

        // Sample every ~0.4 blocks along the path + always check the destination
        final double step = 0.4;
        final int steps = Math.max(1, (int) Math.ceil(distance / step));

        for (int i = 1; i <= steps; i++) {
            final double t = (double) i / steps;
            final Location check = origin.clone().add(
                    movement.getX() * t,
                    movement.getY() * t,
                    movement.getZ() * t
            );
            if (!isInLiquid(check)) return false;
        }
        return true;
    }

    private boolean isInLiquid(@NotNull Location loc) {
        final FishingLiquidType atLoc = FishingLiquidType.fromBlock(loc.getBlock());
        return atLoc == liquidTypeSupplier.get();
    }

    private Vector rotateY(Vector vec, double radians) {
        final double cos = Math.cos(radians);
        final double sin = Math.sin(radians);
        return new Vector(
                vec.getX() * cos - vec.getZ() * sin,
                vec.getY(),
                vec.getX() * sin + vec.getZ() * cos
        );
    }
}