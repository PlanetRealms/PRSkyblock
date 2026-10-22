package com.planetrealms.skyblock.planet.border;

import lombok.Getter;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Shared exposed boundary of all unlocked regions.
 *
 * <p>Every owned cell contributes only edges facing unowned columns. Internal
 * borders disappear automatically. Each resulting contour is simplified for
 * rendering; precise collision always uses {@link PlanetBorder#contains}.</p>
 */
@NotNullByDefault
public final class PlanetBorderOutline {
    private static final int MAX_RUN_LENGTH = 16;
    private static final double MAX_DEVIATION_SQUARED = 0.72 * 0.72;
    // Geometry-only clearance to avoid floating-point boundary oscillation.
    // It is not an inward velocity impulse.
    private static final double CONTACT_EPSILON = 0.002;

    private final PlanetBorder border;
    @Getter
    private final List<Segment> segments;

    PlanetBorderOutline(PlanetBorder border) {
        this.border = border;

        // Direct each edge with owned cells on its left. These orientations
        // work for both outer contours and holes around still-locked regions.
        final Map<Long, List<Edge>> outgoing = new HashMap<>();
        final Set<Edge> remaining = new HashSet<>();
        for (final long cell : border.getCells()) {
            final int x = PlanetBorder.x(cell), z = PlanetBorder.z(cell);
            if (!border.contains(x, z - 1))
                add(outgoing, remaining, x, z, x + 1, z);
            if (!border.contains(x + 1, z))
                add(outgoing, remaining, x + 1, z, x + 1, z + 1);
            if (!border.contains(x, z + 1))
                add(outgoing, remaining, x + 1, z + 1, x, z + 1);
            if (!border.contains(x - 1, z))
                add(outgoing, remaining, x, z + 1, x, z);
        }

        final List<Segment> result = new ArrayList<>();
        while (!remaining.isEmpty()) {
            final Edge first = remaining.iterator().next();
            final List<Vertex> ring = new ArrayList<>();
            Edge edge = first;
            do {
                if (!remaining.remove(edge))
                    throw new IllegalArgumentException("Region outline crosses itself");
                ring.add(new Vertex(edge.ax, edge.az));
                if (ring.size() > border.getCells().size() * 4L)
                    throw new IllegalArgumentException("Region outline is not closed");

                edge = next(edge, outgoing, remaining, first);
                if (edge == null)
                    throw new IllegalArgumentException("Region outline has an open edge");
            } while (!edge.equals(first));
            ring.add(ring.getFirst());
            simplify(ring, result);
        }
        this.segments = List.copyOf(result);
    }

    private static void add(
            Map<Long, List<Edge>> outgoing, Set<Edge> remaining,
            int ax, int az, int bx, int bz
    ) {
        final Edge edge = new Edge(ax, az, bx, bz);
        remaining.add(edge);
        outgoing.computeIfAbsent(PlanetBorder.key(ax, az), ignored -> new ArrayList<>()).add(edge);
    }

    private static @Nullable Edge next(
            Edge previous, Map<Long, List<Edge>> outgoing, Set<Edge> remaining, Edge first
    ) {
        Edge best = null;
        int score = Integer.MIN_VALUE;
        for (final Edge edge : outgoing.getOrDefault(
                PlanetBorder.key(previous.bx, previous.bz), List.of()
        )) {
            if (!remaining.contains(edge) && !edge.equals(first)) continue;

            final int ax = previous.bx - previous.ax, az = previous.bz - previous.az;
            final int bx = edge.bx - edge.ax, bz = edge.bz - edge.az;
            final int turn = ax * bz - az * bx;
            final int priority = turn > 0 ? 3 : turn == 0 ? 2 : 1;
            if (priority > score) {
                best = edge;
                score = priority;
            }
        }
        return best;
    }

    private static void simplify(List<Vertex> ring, List<Segment> result) {
        int start = 0;
        while (start < ring.size() - 1) {
            int last = start + 1;
            final int limit = Math.min(ring.size() - 1, start + MAX_RUN_LENGTH);
            for (int end = start + 2; end <= limit; end++) {
                if (withinDeviation(ring, start, end))
                    last = end;
            }

            final Vertex from = ring.get(start), to = ring.get(last);
            result.add(new Segment(from.x, from.z, to.x, to.z));
            start = last;
        }
    }

    private static boolean withinDeviation(List<Vertex> ring, int start, int end) {
        final Vertex from = ring.get(start), to = ring.get(end);
        final double dx = (double) to.x - from.x, dz = (double) to.z - from.z;
        final double lengthSquared = dx * dx + dz * dz;
        if (lengthSquared == 0) return false;

        for (int i = start + 1; i < end; i++) {
            final Vertex point = ring.get(i);
            final double px = (double) point.x - from.x, pz = (double) point.z - from.z;
            final double t = Math.clamp((px * dx + pz * dz) / lengthSquared, 0, 1);
            final double awayX = px - t * dx, awayZ = pz - t * dz;
            if (awayX * awayX + awayZ * awayZ > MAX_DEVIATION_SQUARED)
                return false;
        }
        return true;
    }

    /**
     * Exact collision check, including the player's horizontal footprint.
     * This can never grant access through an approximated display segment.
     */
    public boolean contains(double x, double z, double radius) {
        return this.border.contains(x - radius, z - radius)
                && this.border.contains(x - radius, z + radius)
                && this.border.contains(x + radius, z - radius)
                && this.border.contains(x + radius, z + radius);
    }

    /**
     * Find a wall contact and choose an inward-facing normal.
     */
    public Contact nearest(double x, double z) {
        Segment nearest = null;
        double best = Double.POSITIVE_INFINITY;
        for (final Segment segment : this.segments) {
            final double distance = segment.distanceSquared(x, z);
            if (distance < best) {
                best = distance;
                nearest = segment;
            }
        }
        if (nearest == null)
            throw new IllegalStateException("Empty planet border outline");

        final double dx = nearest.endX - nearest.startX;
        final double dz = nearest.endZ - nearest.startZ;
        final double t = Math.clamp(
                ((x - nearest.startX) * dx + (z - nearest.startZ) * dz) / (dx * dx + dz * dz)
                , 0, 1
        );
        final double px = nearest.startX + t * dx, pz = nearest.startZ + t * dz;
        final double length = nearest.length();
        double nx = -dz / length, nz = dx / length;
        if (!this.border.contains(px + nx * 0.8, pz + nz * 0.8)) {
            nx = -nx;
            nz = -nz;
        }
        return new Contact(px, pz, nx, nz);
    }

    /**
     * Preserve movement parallel to the border, stopping at the last valid
     * position when a turn or narrow locked passage prevents sliding.
     */
    public Point constrain(
            double fromX, double fromZ, double toX, double toZ, double radius
    ) {
        if (!this.contains(fromX, fromZ, radius))
            return this.contains(toX, toZ, radius)
                    ? new Point(toX, toZ)
                    : this.recover(toX, toZ, radius);

        final double dx = toX - fromX, dz = toZ - fromZ;
        final int steps = Math.max(1, (int) Math.ceil(Math.hypot(dx, dz) / 0.25));
        double safe = 0;
        double blocked = 1;
        boolean collided = false;
        for (int i = 1; i <= steps; i++) {
            final double t = (double) i / steps;
            if (this.contains(fromX + t * dx, fromZ + t * dz, radius)) {
                safe = t;
                continue;
            }
            blocked = t;
            collided = true;
            break;
        }
        if (!collided) return new Point(toX, toZ);

        for (int i = 0; i < 8; i++) {
            final double t = (safe + blocked) / 2;
            if (this.contains(fromX + t * dx, fromZ + t * dz, radius))
                safe = t;
            else
                blocked = t;
        }

        final double safeX = fromX + safe * dx, safeZ = fromZ + safe * dz;
        final Contact contact = this.nearest(fromX + blocked * dx, fromZ + blocked * dz);
        final double tangentX = -contact.normalZ, tangentZ = contact.normalX;
        final double projection = (1 - safe) * (dx * tangentX + dz * tangentZ);
        final double slideX = safeX + projection * tangentX + CONTACT_EPSILON * contact.normalX;
        final double slideZ = safeZ + projection * tangentZ + CONTACT_EPSILON * contact.normalZ;

        if (this.contains(slideX, slideZ, radius))
            return new Point(slideX, slideZ);

        final double t = Math.max(0, safe - CONTACT_EPSILON / Math.max(0.001, Math.hypot(dx, dz)));
        return new Point(fromX + t * dx, fromZ + t * dz);
    }

    /**
     * Recover an exceptional player position outside the unlocked footprint.
     */
    public Point recover(double x, double z, double radius) {
        Point best = null;
        double bestDistance = Double.POSITIVE_INFINITY;
        for (final Segment segment : this.segments) {
            final double dx = segment.endX - segment.startX;
            final double dz = segment.endZ - segment.startZ;
            final double length = segment.length();
            final double t = Math.clamp(
                    ((x - segment.startX) * dx + (z - segment.startZ) * dz)
                            / (length * length)
                    , 0, 1);
            final double px = segment.startX + t * dx, pz = segment.startZ + t * dz;
            for (int sign : new int[]{-1, 1}) {
                for (double distance = radius + 0.15; distance <= 6; distance += 0.25) {
                    final double cx = px + sign * (-dz / length) * distance;
                    final double cz = pz + sign * (dx / length) * distance;
                    if (!this.contains(cx, cz, radius)) continue;
                    final double away = (cx - x) * (cx - x) + (cz - z) * (cz - z);
                    if (away < bestDistance) {
                        bestDistance = away;
                        best = new Point(cx, cz);
                    }
                    break;
                }
            }
        }
        if (best != null) return best;

        // Exceptional fallback for large gaps or very sharp concave corners.
        for (final long cell : this.border.getCells()) {
            final double cx = PlanetBorder.x(cell) + 0.5;
            final double cz = PlanetBorder.z(cell) + 0.5;
            if (!this.contains(cx, cz, radius)) continue;
            final double away = (cx - x) * (cx - x) + (cz - z) * (cz - z);
            if (away < bestDistance) {
                bestDistance = away;
                best = new Point(cx, cz);
            }
        }
        if (best != null) return best;
        throw new IllegalStateException("Planet has no safe unlocked region position");
    }

    private record Vertex(int x, int z) {
    }

    private record Edge(int ax, int az, int bx, int bz) {
    }

    public record Point(double x, double z) {
    }

    public record Contact(double x, double z, double normalX, double normalZ) {
    }

    public record Segment(double startX, double startZ, double endX, double endZ) {
        public double length() {
            return Math.hypot(this.endX - this.startX, this.endZ - this.startZ);
        }

        public double distanceSquared(Location location) {
            return this.distanceSquared(location.getX(), location.getZ());
        }

        public double distanceSquared(double x, double z) {
            final double dx = this.endX - this.startX, dz = this.endZ - this.startZ;
            final double lengthSquared = dx * dx + dz * dz;
            final double t = Math.clamp(
                    ((x - this.startX) * dx + (z - this.startZ) * dz) / lengthSquared,
                    0, 1
            );
            final double awayX = x - this.startX - t * dx;
            final double awayZ = z - this.startZ - t * dz;
            return awayX * awayX + awayZ * awayZ;
        }
    }
}
