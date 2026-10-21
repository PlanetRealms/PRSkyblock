package com.planetrealms.skyblock.planet.border;

import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * The shared X/Z outline used by both the border renderer and player movement.
 *
 * <p>Short block-sized staircases are approximated by straight chords. This
 * does not change which blocks can be placed or broken; those checks continue
 * to use the exact configured border.</p>
 */
public final class PlanetBorderOutline {
    private static final int MAX_SEGMENT_LENGTH = 16;
    private static final double MAX_DEVIATION_SQUARED = 0.72 * 0.72;

    private final @NotNull List<Segment> segments;
    private final boolean counterClockwise;

    PlanetBorderOutline(@NotNull PlanetBorder border) {
        final List<PlanetBorder.BlockPosition> positions = border.blocks();
        final List<PlanetBorder.BlockPosition> ordered = new ArrayList<>(positions.size() + 1);
        PlanetBorder.BlockPosition current = positions.getFirst();
        PlanetBorder.BlockPosition previous = null;
        final PlanetBorder.BlockPosition first = current;

        // The border constructor has already validated a single closed loop.
        do {
            ordered.add(current);
            final PlanetBorder.BlockPosition next = next(border, current, previous);
            if (next == null || ordered.size() > positions.size())
                throw new IllegalArgumentException("Invalid planet border outline");

            previous = current;
            current = next;
        } while (!current.equals(first));

        if (ordered.size() != positions.size())
            throw new IllegalArgumentException("Disconnected planet border outline");

        ordered.add(first);
        final List<Segment> simplified = new ArrayList<>();

        int start = 0;
        while (start < ordered.size() - 1) {
            int last = start + 1;
            final int limit = Math.min(ordered.size() - 1, start + MAX_SEGMENT_LENGTH);
            for (int end = start + 2; end <= limit; end++) {
                if (withinDeviation(ordered, start, end))
                    last = end;
            }

            final var from = ordered.get(start);
            final var to = ordered.get(last);
            simplified.add(new Segment(
                    from.x() + 0.5, from.z() + 0.5,
                    to.x() + 0.5, to.z() + 0.5
            ));
            start = last;
        }

        this.segments = List.copyOf(simplified);
        double signedArea = 0;
        for (final Segment segment : this.segments)
            signedArea += segment.startX * segment.endZ - segment.endX * segment.startZ;
        this.counterClockwise = signedArea > 0;
    }

    public @NotNull List<Segment> segments() {
        return this.segments;
    }

    /**
     * Check the player's circular horizontal footprint against the visible wall.
     * Collision radius is slightly conservative at corners.
     */
    public boolean contains(double x, double z, double radius) {
        boolean inside = false;
        final double radiusSquared = radius * radius;

        for (final Segment segment : this.segments) {
            if ((segment.startZ > z) != (segment.endZ > z)
                    && x < segment.startX + (z - segment.startZ)
                    * (segment.endX - segment.startX) / (segment.endZ - segment.startZ))
                inside = !inside;

            if (segment.distanceSquared(x, z) < radiusSquared)
                return false;
        }

        return inside;
    }

    /** Return the nearest point on the wall and its inward-facing unit normal. */
    public @NotNull Contact nearest(double x, double z) {
        Segment nearest = null;
        double minimum = Double.POSITIVE_INFINITY;

        for (final Segment segment : this.segments) {
            final double distance = segment.distanceSquared(x, z);
            if (distance >= minimum) continue;
            minimum = distance;
            nearest = segment;
        }

        if (nearest == null)
            throw new IllegalStateException("Empty planet border outline");

        return this.contact(nearest, x, z);
    }

    private @NotNull Contact contact(@NotNull Segment nearest, double x, double z) {
        final double dx = nearest.endX - nearest.startX;
        final double dz = nearest.endZ - nearest.startZ;
        final double t = Math.max(0, Math.min(1,
                ((x - nearest.startX) * dx + (z - nearest.startZ) * dz)
                / (dx * dx + dz * dz)
        ));
        final double length = nearest.length();
        final double direction = this.counterClockwise ? 1 : -1;

        return new Contact(
                nearest.startX + t * dx, nearest.startZ + t * dz,
                -direction * dz / length, direction * dx / length
        );
    }

    /**
     * Preserve tangential motion when a player walks into the wall. If the
     * attempted slide is unsafe near a corner, stop at the last safe point.
     */
    public @NotNull Point constrain(
            double fromX, double fromZ, double toX, double toZ, double radius
    ) {
        if (!this.contains(fromX, fromZ, radius))
            return this.contains(toX, toZ, radius)
                    ? new Point(toX, toZ)
                    : this.recover(toX, toZ, radius);

        final double dx = toX - fromX;
        final double dz = toZ - fromZ;
        final int steps = Math.max(1, (int) Math.ceil(Math.hypot(dx, dz) / 0.25));
        double safeT = 0;
        double unsafeT = 1;
        boolean hit = false;

        // Also detect a full step that crosses outside and returns inside.
        for (int i = 1; i <= steps; i++) {
            final double t = (double) i / steps;
            if (this.contains(fromX + t * dx, fromZ + t * dz, radius)) {
                safeT = t;
                continue;
            }
            unsafeT = t;
            hit = true;
            break;
        }

        if (!hit)
            return new Point(toX, toZ);

        for (int i = 0; i < 8; i++) {
            final double middle = (safeT + unsafeT) / 2;
            if (this.contains(fromX + middle * dx, fromZ + middle * dz, radius))
                safeT = middle;
            else
                unsafeT = middle;
        }

        final double safeX = fromX + safeT * dx;
        final double safeZ = fromZ + safeT * dz;
        final Contact wall = this.nearest(fromX + unsafeT * dx, fromZ + unsafeT * dz);
        final double tangentX = -wall.normalZ;
        final double tangentZ = wall.normalX;
        final double tangentDistance = (1 - safeT) * (dx * tangentX + dz * tangentZ);
        final double slideX = safeX + tangentX * tangentDistance + wall.normalX * 0.03;
        final double slideZ = safeZ + tangentZ * tangentDistance + wall.normalZ * 0.03;

        if (this.contains(slideX, slideZ, radius))
            return new Point(slideX, slideZ);

        // Remain just inside the boundary, preserving the player's Y and rotation.
        final double t = Math.max(0, safeT - 0.03 / Math.max(0.001, Math.hypot(dx, dz)));
        return new Point(fromX + t * dx, fromZ + t * dz);
    }

    /**
     * Recovery for players teleported or loaded outside the visible boundary.
     * Only reached during an invalid movement origin, not ordinary movement.
     */
    public @NotNull Point recover(double x, double z, double radius) {
        Point closest = null;
        double closestDistance = Double.POSITIVE_INFINITY;

        // Corners may not have enough clearance along the nearest segment's
        // normal. Try adjacent sections too and choose the closest safe result.
        for (final Segment segment : this.segments) {
            final Contact contact = this.contact(segment, x, z);

            for (double offset = radius + 0.15; offset <= 6; offset += 0.25) {
                final double candidateX = contact.x + contact.normalX * offset;
                final double candidateZ = contact.z + contact.normalZ * offset;
                if (!this.contains(candidateX, candidateZ, radius))
                    continue;

                final double dx = candidateX - x;
                final double dz = candidateZ - z;
                final double distance = dx * dx + dz * dz;
                if (distance < closestDistance) {
                    closestDistance = distance;
                    closest = new Point(candidateX, candidateZ);
                }
                break;
            }
        }

        if (closest != null) return closest;
        throw new IllegalStateException("Planet border has no safe interior position");
    }

    private static PlanetBorder.BlockPosition next(
            @NotNull PlanetBorder border,
            @NotNull PlanetBorder.BlockPosition current,
            PlanetBorder.BlockPosition previous
    ) {
        final int x = current.x(), z = current.z();
        final int[][] positions = {{x + 1, z}, {x, z + 1}, {x - 1, z}, {x, z - 1}};
        for (final int[] position : positions) {
            final var candidate = new PlanetBorder.BlockPosition(position[0], position[1]);
            if (!candidate.equals(previous) && border.isBorder(candidate.x(), candidate.z()))
                return candidate;
        }
        return null;
    }

    private static boolean withinDeviation(
            @NotNull List<PlanetBorder.BlockPosition> outline, int first, int last
    ) {
        final var from = outline.get(first);
        final var to = outline.get(last);
        final double dx = (double) to.x() - from.x();
        final double dz = (double) to.z() - from.z();
        final double lengthSquared = dx * dx + dz * dz;

        for (int i = first + 1; i < last; i++) {
            final var point = outline.get(i);
            final double px = (double) point.x() - from.x();
            final double pz = (double) point.z() - from.z();
            final double t = Math.max(0, Math.min(1,
                    (px * dx + pz * dz) / lengthSquared
            ));
            final double awayX = px - t * dx;
            final double awayZ = pz - t * dz;
            if (awayX * awayX + awayZ * awayZ > MAX_DEVIATION_SQUARED)
                return false;
        }
        return true;
    }

    public record Point(double x, double z) {
    }

    public record Contact(double x, double z, double normalX, double normalZ) {
    }

    public record Segment(double startX, double startZ, double endX, double endZ) {
        public double length() {
            return Math.hypot(this.endX - this.startX, this.endZ - this.startZ);
        }

        public double distanceSquared(@NotNull Location location) {
            return this.distanceSquared(location.getX(), location.getZ());
        }

        public double distanceSquared(double x, double z) {
            final double dx = this.endX - this.startX;
            final double dz = this.endZ - this.startZ;
            final double t = Math.max(0, Math.min(1,
                    ((x - this.startX) * dx + (z - this.startZ) * dz) / (dx * dx + dz * dz)
            ));
            final double awayX = x - this.startX - t * dx;
            final double awayZ = z - this.startZ - t * dz;
            return awayX * awayX + awayZ * awayZ;
        }
    }
}
