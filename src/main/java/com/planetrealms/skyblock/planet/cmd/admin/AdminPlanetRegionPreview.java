package com.planetrealms.skyblock.planet.cmd.admin;

import com.planetrealms.skyblock.planet.border.PlanetBorder;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Display;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Private, lightweight preview for a region editor session.
 *
 * <p>Selection changes rebuild the static particle index. Only nearby points
 * are sent to the editor, with a per-update cap. One hidden-by-default text
 * display per region provides an in-world label.</p>
 */
final class AdminPlanetRegionPreview {
    private static final int RADIUS = 48;
    private static final int MAX_POINTS_PER_UPDATE = 160;
    private static final int MAX_LABELS = 64;
    private static final int LABEL_RADIUS = 64;
    private static final float LABEL_SCALE = 2.0f;

    private static final Particle.DustOptions[] REGION_COLORS = {
            new Particle.DustOptions(Color.fromRGB(105, 200, 162), 1.25f),
            new Particle.DustOptions(Color.fromRGB(107, 173, 227), 1.25f),
            new Particle.DustOptions(Color.fromRGB(184, 149, 232), 1.25f),
            new Particle.DustOptions(Color.fromRGB(227, 147, 189), 1.25f),
            new Particle.DustOptions(Color.fromRGB(125, 209, 213), 1.25f),
            new Particle.DustOptions(Color.fromRGB(193, 209, 134), 1.25f)
    };
    private static final NamedTextColor[] LABEL_COLORS = {
            NamedTextColor.GREEN, NamedTextColor.AQUA, NamedTextColor.LIGHT_PURPLE,
            NamedTextColor.RED, NamedTextColor.DARK_AQUA, NamedTextColor.YELLOW
    };
    private static final Particle.DustOptions CONNECTION_COLOR =
            new Particle.DustOptions(Color.fromRGB(255, 196, 88), 1.7f);
    private static final Particle.DustOptions BLOCKED_COLOR =
            new Particle.DustOptions(Color.fromRGB(218, 98, 98), 1.4f);

    private final @NotNull World world;
    private final @NotNull Map<Long, List<ParticlePoint>> pointsByChunk = new HashMap<>();
    private final @NotNull Map<String, TextDisplay> labels = new HashMap<>();
    private final @NotNull Map<String, LabelAnchor> labelAnchors = new HashMap<>();

    private boolean dirty = true;
    private int frame;

    AdminPlanetRegionPreview(@NotNull World world) {
        this.world = world;
    }

    void invalidate() {
        this.dirty = true;
    }

    void tick(
            @NotNull Player player,
            @NotNull Map<String, ? extends Map<PlanetBorder.BlockPosition, BlockState>> selections,
            @NotNull Map<String, Set<String>> links,
            String starting
    ) {
        if (this.dirty) {
            this.rebuild(selections, links, starting);
            this.dirty = false;
        }
        this.drawLabels(player);
        this.drawParticles(player);
    }

    /**
     * Builds preview geometry from the marked perimeter columns, even if an
     * outline is not yet closed. Validating full regions remains a separate step.
     */
    private void rebuild(
            @NotNull Map<String, ? extends Map<PlanetBorder.BlockPosition, BlockState>> selections,
            @NotNull Map<String, Set<String>> links,
            String starting
    ) {
        this.pointsByChunk.clear();
        this.labelAnchors.clear();

        final Map<Long, String> ownership = new HashMap<>();
        int index = 0;

        for (final var region : selections.entrySet()) {
            final String id = region.getKey();
            final var positions = region.getValue();
            if (positions.isEmpty()) continue;

            final int colorIndex = index++ % REGION_COLORS.length;
            final Particle.DustOptions color = REGION_COLORS[colorIndex];
            double sumX = 0;
            double sumZ = 0;
            int topY = this.world.getMinHeight();
            for (final var selected : positions.entrySet()) {
                final var position = selected.getKey();
                final double x = position.x() + 0.5;
                final double z = position.z() + 0.5;
                this.addPoint(new ParticlePoint(x, z, color, false));
                ownership.put(cellKey(position.x(), position.z()), id);
                sumX += x;
                sumZ += z;
                topY = Math.max(topY, selected.getValue().getY());
            }

            // Remember anchors even when their chunks are unloaded. Labels
            // appear as the editor approaches, without forcing chunk loads.
            if (this.labelAnchors.size() < MAX_LABELS) {
                final Location position = new Location(
                        this.world,
                        sumX / positions.size(),
                        Math.min(this.world.getMaxHeight() - 1, topY + 5.0),
                        sumZ / positions.size()
                );
                this.labelAnchors.put(
                        id, new LabelAnchor(
                                position, id.equals(starting),
                                LABEL_COLORS[colorIndex]
                        )
                );
            }
        }

        // Mark physical interfaces separately. An allowed directed link in
        // either direction makes the shared boundary gold; otherwise it is red.
        for (final var entry : ownership.entrySet()) {
            final int x = (int) (entry.getKey() >> 32);
            final int z = (int) (long) entry.getKey();
            final String from = entry.getValue();

            final String east = ownership.get(cellKey(x + 1, z));
            if (east != null && !east.equals(from))
                this.addConnection(x + 1, z + 0.5, true, connects(links, from, east));

            final String south = ownership.get(cellKey(x, z + 1));
            if (south != null && !south.equals(from))
                this.addConnection(x + 0.5, z + 1, false, connects(links, from, south));
        }

        // Reuse existing displays; remove labels for deleted/empty regions.
        this.labels.entrySet().removeIf(entry -> {
            if (this.labelAnchors.containsKey(entry.getKey())
                    && entry.getValue().isValid())
                return false;
            if (entry.getValue().isValid())
                entry.getValue().remove();
            return true;
        });
    }

    private void drawLabels(@NotNull Player player) {
        final Location viewer = player.getLocation();
        for (final var entry : this.labelAnchors.entrySet()) {
            final LabelAnchor anchor = entry.getValue();
            final Location position = anchor.position();
            final double dx = position.getX() - viewer.getX();
            final double dz = position.getZ() - viewer.getZ();

            if (dx * dx + dz * dz > LABEL_RADIUS * LABEL_RADIUS) {
                final TextDisplay old = this.labels.remove(entry.getKey());
                if (old != null && old.isValid())
                    old.remove();
                continue;
            }

            if (!this.world.isChunkLoaded(position.getBlockX() >> 4,
                    position.getBlockZ() >> 4)) {
                final TextDisplay old = this.labels.remove(entry.getKey());
                if (old != null && old.isValid())
                    old.remove();
                continue;
            }

            this.updateLabel(player, entry.getKey(), anchor.starting(),
                    anchor.color(), position);
        }
    }

    private void updateLabel(
            @NotNull Player player,
            @NotNull String id,
            boolean starting,
            @NotNull NamedTextColor color,
            @NotNull Location location
    ) {
        TextDisplay display = this.labels.get(id);
        if (display != null && !display.isValid()) {
            this.labels.remove(id);
            display = null;
        }

        if (display == null) {
            if (!this.world.isChunkLoaded(location.getBlockX() >> 4, location.getBlockZ() >> 4))
                return;

            display = this.world.spawn(location, TextDisplay.class, entity -> {
                entity.setVisibleByDefault(false);
                entity.setPersistent(false);
                entity.setGravity(false);
                entity.setInvulnerable(true);
                entity.setBillboard(Display.Billboard.CENTER);
                entity.setShadowed(true);
                entity.setSeeThrough(true);
                entity.setDefaultBackground(false);
                entity.setBackgroundColor(Color.fromARGB(0, 0, 0, 0));
                entity.setAlignment(TextDisplay.TextAlignment.CENTER);
                entity.setViewRange(2.0f);
                entity.setTransformation(new Transformation(
                        new Vector3f(),
                        new Quaternionf(),
                        new Vector3f(LABEL_SCALE, LABEL_SCALE, LABEL_SCALE),
                        new Quaternionf()
                ));
                entity.setDisplayWidth(10.0f);
                entity.setDisplayHeight(3.0f);
            });
            this.labels.put(id, display);
            player.showEntity(INSTANCE, display);
        } else if (display.getLocation().distanceSquared(location) > 4.0
                && this.world.isChunkLoaded(location.getBlockX() >> 4, location.getBlockZ() >> 4)) {
            display.teleport(location);
        }

        final Component title = Component.text(id, color)
                .append(starting
                        ? Component.text("  [START]", NamedTextColor.GREEN)
                        : Component.empty());
        if (!title.equals(display.text()))
            display.text(title);
    }

    private void addConnection(double x, double z, boolean east, boolean allowed) {
        final Particle.DustOptions color = allowed ? CONNECTION_COLOR : BLOCKED_COLOR;
        for (int i = -1; i <= 1; i++) {
            final double offset = i * 0.3;
            this.addPoint(new ParticlePoint(
                    x + (east ? 0 : offset),
                    z + (east ? offset : 0),
                    color,
                    true
            ));
        }
    }

    private void addPoint(@NotNull ParticlePoint point) {
        final int chunkX = ((int) Math.floor(point.x())) >> 4;
        final int chunkZ = ((int) Math.floor(point.z())) >> 4;
        this.pointsByChunk.computeIfAbsent(
                cellKey(chunkX, chunkZ),
                ignored -> new ArrayList<>()
        ).add(point);
    }

    private void drawParticles(@NotNull Player player) {
        final Location position = player.getLocation();
        final int centerChunkX = position.getBlockX() >> 4;
        final int centerChunkZ = position.getBlockZ() >> 4;
        final int chunks = (RADIUS + 15) >> 4;
        final double squaredRadius = (double) RADIUS * RADIUS;
        final List<ParticlePoint> nearby = new ArrayList<>();

        for (int chunkX = centerChunkX - chunks; chunkX <= centerChunkX + chunks; chunkX++) {
            for (int chunkZ = centerChunkZ - chunks; chunkZ <= centerChunkZ + chunks; chunkZ++) {
                final List<ParticlePoint> points = this.pointsByChunk.get(cellKey(chunkX, chunkZ));
                if (points == null) continue;
                for (final ParticlePoint point : points) {
                    final double dx = point.x() - position.getX();
                    final double dz = point.z() - position.getZ();
                    if (dx * dx + dz * dz <= squaredRadius)
                        nearby.add(point);
                }
            }
        }

        if (nearby.isEmpty()) return;

        // A rotating window keeps very dense contours visible across updates
        // without sending every particle at once.
        final int count = Math.min(MAX_POINTS_PER_UPDATE, nearby.size());
        final int offset = Math.floorMod((long) this.frame++ * MAX_POINTS_PER_UPDATE, nearby.size());
        final double y = position.getY() + 0.3;

        for (int i = 0; i < count; i++) {
            final ParticlePoint point = nearby.get((offset + i) % nearby.size());
            player.spawnParticle(
                    Particle.DUST,
                    point.x(), y, point.z(),
                    1, 0, 0, 0, 0, point.color()
            );
            player.spawnParticle(
                    Particle.DUST,
                    point.x(), y + (point.connection() ? 2.4 : 1.8), point.z(),
                    1, 0, 0, 0, 0, point.color()
            );
        }
    }

    void close() {
        for (final TextDisplay label : this.labels.values()) {
            if (label.isValid())
                label.remove();
        }
        this.labels.clear();
        this.labelAnchors.clear();
        this.pointsByChunk.clear();
    }

    private static boolean connects(
            Map<String, Set<String>> links,
            String first, String second
    ) {
        return links.getOrDefault(first, Set.of()).contains(second)
                || links.getOrDefault(second, Set.of()).contains(first);
    }

    private static long cellKey(int x, int z) {
        return ((long) x << 32) | (z & 0xFFFFFFFFL);
    }

    private record LabelAnchor(
            @NotNull Location position,
            boolean starting,
            @NotNull NamedTextColor color
    ) {
    }

    private record ParticlePoint(
            double x, double z,
            @NotNull Particle.DustOptions color,
            boolean connection
    ) {
    }
}
