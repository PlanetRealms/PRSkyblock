package gg.mylittleplanet.skyblock.player.fishing.task.bite.approaches.line;

import lombok.experimental.UtilityClass;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

@UtilityClass
public class FishLinePath {
    private static final Random RANDOM = new Random();

    public static @NotNull Location @NotNull [] createCurve(@NotNull Location start, @NotNull Location end) {
        final double dx = end.getX() - start.getX();
        final double dz = end.getZ() - start.getZ();
        final double len = Math.hypot(dx, dz);
        final double nx = len > 0.001 ? -dz / len : 0;
        final double nz = len > 0.001 ? dx / len : 0;

        final double sideOffset = Math.min(0.9, 0.25 + len * 0.1);
        final boolean useTwoCurves = RANDOM.nextBoolean();

        final Location control1 = createControlPoint(start, end, dx, dz, nx, nz, sideOffset, 0.5, 1.0);

        if (useTwoCurves) {
            final Location control2 = createControlPoint(start, end, dx, dz, nx, nz, sideOffset * 0.6, 0.75, -1.0);
            return new Location[]{start, control1, control2, end};
        }
        return new Location[]{start, control1, end};
    }

    public static @NotNull Location getPosition(@NotNull Location @NotNull[] points,
                                                @NotNull Location endPoint,
                                                final float progress) {
        // Ensure the last point is the provided endPoint
        points[points.length - 1] = endPoint;

        // Clamp progress to [0,1]
        final float p = Math.max(0f, Math.min(1f, progress));
        if (p >= 1f) return endPoint;

        final int totalSegments = points.length - 1; // number of segments
        final float t = p * totalSegments;
        final int segment = Math.min((int) t, totalSegments - 1); // avoid segment == last index
        final float local = t - segment;

        return lerp(points[segment], points[segment + 1], local);
    }

    public static void applyBob(@NotNull Location pos, final float progress) {
        if (progress >= 0.75f) return;
        final double bob = Math.sin(progress * Math.PI * 2) * 0.15 * (1 - progress * 1.5) * bell(progress);
        pos.setY(pos.getY() + bob);
    }

    private static @NotNull Location createControlPoint(@NotNull Location start,
                                                        @NotNull Location end,
                                                        final double dx,
                                                        final double dz,
                                                        final double nx,
                                                        final double nz,
                                                        final double sideBase,
                                                        final double t,
                                                        final double sideMult) {
        final double side = sideBase * sideMult * (RANDOM.nextBoolean() ? 1 : -1);
        return new Location(start.getWorld(),
                start.getX() + dx * t + nx * side,
                start.getY() + (end.getY() - start.getY()) * t,
                start.getZ() + dz * t + nz * side);
    }

    private static @NotNull Location lerp(@NotNull Location a, @NotNull Location b, final float t) {
        return new Location(a.getWorld(),
                lerp(a.getX(), b.getX(), t),
                a.getY(),
                lerp(a.getZ(), b.getZ(), t));
    }

    private static double lerp(final double a, final double b, final float t) {
        return a + (b - a) * t;
    }

    private static double bell(final float t) {
        return 4 * t * (1 - t);
    }
}
