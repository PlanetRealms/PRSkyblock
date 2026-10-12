package com.planetrealms.skyblock.planet.cmd.admin;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.commons.utils.PastesDevUtil;
import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.planet.region.PlanetRegions;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Temporary world editor for creating region contours and progression links.
 *
 * <p>Outlines are marked with redstone blocks and restored on export, quit,
 * or plugin disable. A verified contour is filled into owned X/Z columns;
 * adjacent regions must not overlap or share a column.</p>
 */
public final class AdminPlanetRegionTool implements Listener {
    private static final String PERMISSION = "pr.admin.command.adminplanet";
    private static final int MAX_REGION_COLUMNS = 200_000;
    private static final int TARGET_DISTANCE = 10;

    private final Map<UUID, Session> sessions = new HashMap<>();

    public void select(@NotNull Player player, @NotNull String id) {
        if (!id.matches("[a-z0-9_-]{1,40}")) {
            this.message(player, "<red>Use a lowercase region ID with letters, numbers, _ or -.");
            return;
        }

        final Session session = this.sessions.computeIfAbsent(
                player.getUniqueId(), ignored -> new Session(player.getWorld())
        );
        if (!session.world.equals(player.getWorld())) {
            this.message(player, "<red>Finish this session in its original world.");
            return;
        }

        session.active = id;
        session.selections.computeIfAbsent(id, ignored -> new LinkedHashMap<>());
        this.message(player, "<green>Editing region <white>" + id + "<green>. Click blocks to outline it.");
    }

    public void link(@NotNull Player player, @NotNull String from, @NotNull String to) {
        final Session session = this.sessions.get(player.getUniqueId());
        if (session == null || !session.selections.containsKey(from)
                || !session.selections.containsKey(to)) {
            this.message(player, "<red>Select both regions before creating their unlock link.");
            return;
        }
        session.links.computeIfAbsent(from, ignored -> new HashSet<>()).add(to);
        this.message(player, "<green>" + from + " can unlock " + to + ".");
    }

    public void starting(@NotNull Player player, @NotNull String id) {
        final Session session = this.sessions.get(player.getUniqueId());
        if (session == null || !session.selections.containsKey(id)) {
            this.message(player, "<red>Unknown region in your current editing session.");
            return;
        }
        session.starting = id;
        this.message(player, "<green>Starting region: <white>" + id);
    }

    public void verify(@NotNull Player player) {
        final Session session = this.sessions.get(player.getUniqueId());
        if (session == null) {
            this.message(player, "<red>No active region editor.");
            return;
        }
        try {
            final PlanetRegions regions = this.build(session);
            this.message(player, "<green>Validated " + regions.regions().size()
                    + " regions and their unlock links.");
        } catch (IllegalArgumentException ex) {
            this.message(player, "<red>Invalid region layout: <gray>" + ex.getMessage());
        }
    }

    public void export(@NotNull Player player) {
        final Session session = this.sessions.get(player.getUniqueId());
        if (session == null) {
            this.message(player, "<red>No active region editor.");
            return;
        }

        final PlanetRegions regions;
        try {
            regions = this.build(session);
        } catch (IllegalArgumentException ex) {
            this.message(player, "<red>Cannot export: <gray>" + ex.getMessage());
            return;
        }

        final JsonObject root = new JsonObject();
        root.addProperty("startingRegion", regions.startingRegion());
        final JsonObject definitions = new JsonObject();

        for (final var entry : regions.regions().entrySet()) {
            final JsonObject region = new JsonObject();
            final JsonArray columns = new JsonArray();
            entry.getValue().columns().stream()
                    .sorted((left, right) -> {
                        final int compareX = Integer.compare(left.x(), right.x());
                        return compareX == 0 ? Integer.compare(left.z(), right.z()) : compareX;
                    })
                    .forEach(position -> {
                        final JsonArray pair = new JsonArray();
                        pair.add(position.x());
                        pair.add(position.z());
                        columns.add(pair);
                    });
            region.add("columns", columns);

            final JsonArray unlocks = new JsonArray();
            entry.getValue().unlocks().stream().sorted().forEach(unlocks::add);
            region.add("unlocks", unlocks);
            definitions.add(entry.getKey(), region);
        }

        root.add("regions", definitions);
        final String json = new GsonBuilder().setPrettyPrinting().create().toJson(root);
        this.message(player, "<yellow>Uploading validated region layout...");

        PastesDevUtil.uploadAsync(json, "application/json")
                .whenComplete((url, error) ->
                        Bukkit.getScheduler().runTask(INSTANCE, () -> {
                            if (!player.isOnline()) return;
                            if (error != null) {
                                this.message(player, "<red>Export failed: " + error.getMessage());
                                return;
                            }
                            this.message(player, "<green>Region layout exported: <white>" + url);
                        })
                );
    }

    public void clear(@NotNull Player player) {
        final Session session = this.sessions.remove(player.getUniqueId());
        if (session == null) return;

        for (final var region : session.selections.values()) {
            for (final BlockState state : region.values())
                state.update(true, false);
        }
        this.message(player, "<green>Region selection cleared and blocks restored.");
    }

    @EventHandler
    private void onClick(@NotNull PlayerInteractEvent event) {
        final Player player = event.getPlayer();
        final Session session = this.sessions.get(player.getUniqueId());
        if (session == null || session.active == null
                || !player.hasPermission(PERMISSION)
                || event.getHand() == EquipmentSlot.OFF_HAND
                || (event.getAction() != Action.LEFT_CLICK_BLOCK
                    && event.getAction() != Action.RIGHT_CLICK_BLOCK))
            return;

        final Block block = event.getClickedBlock();
        if (block == null || !session.world.equals(block.getWorld())) return;

        event.setCancelled(true);
        final var selection = session.selections.get(session.active);
        final var coordinate = new PlanetBorder.BlockPosition(block.getX(), block.getZ());
        final BlockState previous = selection.remove(coordinate);
        if (previous != null) {
            previous.update(true, false);
            return;
        }

        for (final var other : session.selections.entrySet()) {
            if (!other.getKey().equals(session.active)
                    && other.getValue().containsKey(coordinate)) {
                this.message(player, "<red>This column is already marked for " + other.getKey());
                return;
            }
        }

        selection.put(coordinate, block.getState());
        block.setType(Material.REDSTONE_BLOCK, false);
    }

    @EventHandler
    private void onQuit(@NotNull PlayerQuitEvent event) {
        this.clear(event.getPlayer());
    }

    @EventHandler
    private void onDisable(@NotNull PluginDisableEvent event) {
        if (event.getPlugin() != INSTANCE) return;
        for (final UUID id : List.copyOf(this.sessions.keySet())) {
            final Player player = Bukkit.getPlayer(id);
            if (player != null)
                this.clear(player);
        }
    }

    private @NotNull PlanetRegions build(@NotNull Session session) {
        if (session.starting == null)
            throw new IllegalArgumentException("Set a starting region first.");

        final Map<String, PlanetRegions.Region> definitions = new HashMap<>();
        for (final var entry : session.selections.entrySet()) {
            final List<PlanetBorder.BlockPosition> perimeter = new ArrayList<>(entry.getValue().keySet());
            final PlanetBorder border = new PlanetBorder(perimeter);

            final int minX = perimeter.stream().mapToInt(PlanetBorder.BlockPosition::x).min().orElseThrow();
            final int maxX = perimeter.stream().mapToInt(PlanetBorder.BlockPosition::x).max().orElseThrow();
            final int minZ = perimeter.stream().mapToInt(PlanetBorder.BlockPosition::z).min().orElseThrow();
            final int maxZ = perimeter.stream().mapToInt(PlanetBorder.BlockPosition::z).max().orElseThrow();
            final long area = ((long) maxX - minX + 1) * ((long) maxZ - minZ + 1);
            if (area > MAX_REGION_COLUMNS)
                throw new IllegalArgumentException("Region too large: " + entry.getKey());

            final Set<PlanetBorder.BlockPosition> columns = new HashSet<>(perimeter);
            for (int x = minX + 1; x < maxX; x++) {
                for (int z = minZ + 1; z < maxZ; z++) {
                    if (border.contains(x, z))
                        columns.add(new PlanetBorder.BlockPosition(x, z));
                }
            }

            definitions.put(entry.getKey(), new PlanetRegions.Region(
                    columns, session.links.getOrDefault(entry.getKey(), Set.of())
            ));
        }
        return new PlanetRegions(session.starting, definitions);
    }

    private void message(@NotNull Player player, @NotNull String message) {
        player.sendMessage(ColorUtils.color(message));
    }

    private static final class Session {
        private final World world;
        private final Map<String, Map<PlanetBorder.BlockPosition, BlockState>> selections = new LinkedHashMap<>();
        private final Map<String, Set<String>> links = new HashMap<>();
        private String starting;
        private String active;

        private Session(World world) {
            this.world = world;
        }
    }
}
