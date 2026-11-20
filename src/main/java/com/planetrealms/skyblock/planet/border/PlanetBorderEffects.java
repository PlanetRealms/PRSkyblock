package com.planetrealms.skyblock.planet.border;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.planet.region.PlanetRegionsConfig;
import com.planetrealms.skyblock.planet.region.PlanetRegionUnlockRequirements;
import com.planetrealms.skyblock.planet.region.gui.PlanetRegionConfirmUnlockGUI;
import com.planetrealms.toolkit.entity.PacketItemDisplay;
import com.planetrealms.toolkit.entity.PacketTextDisplay;
import com.planetrealms.toolkit.task.TaskContext;
import com.planetrealms.toolkit.task.Tasks;
import io.papermc.paper.event.packet.PlayerChunkLoadEvent;
import io.papermc.paper.event.packet.PlayerChunkUnloadEvent;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Packet-only border panels shared between nearby viewers, plus per-viewer
 * region labels. Members receive an Interaction even when costs are unmet,
 * so clicking a blocked border can explain how to unlock it.
 * Collision is updated independently. Immutable render indexes and detached
 * panel construction are prepared asynchronously, while viewer bookkeeping,
 * packets, and real Bukkit Interaction entities remain on the main thread.
 */
@NotNullByDefault
public final class PlanetBorderEffects implements Listener {
    private static final int UPDATE_TICKS = 5;
    private static final int TEXT_UPDATE_TICKS = 20;
    private static final int STATIONARY_REFRESH_TICKS = 40;
    private static final int IDLE_RETENTION_TICKS = 40;
    private static final int PENDING_RETENTION_TICKS = 40;

    private static final int ENTER_RADIUS = 40;
    private static final int EXIT_RADIUS = 50;
    private static final int MAX_RUNS_PER_PLAYER = 32;
    private static final int MAX_ACTIVE_PANELS = 192;
    private static final double RETAINED_RUN_PRIORITY = 20.0;
    private static final double MOVE_REFRESH_SQUARED = 0.25;

    private static final double PANEL_HEIGHT = 6.0;
    private static final float PANEL_DEPTH = 1.0f;

    private static final double MARKER_ENTER_RADIUS = 24.0;
    private static final double MARKER_EXIT_RADIUS = 28.0;
    private static final double MARKER_FRONT_OFFSET = 0.75;
    private static final float MARKER_TEXT_SCALE = 1.25f;
    private static final Color MARKER_TEXT_BACKGROUND = Color.fromARGB(218, 12, 16, 25);
    private static final double MARKER_INTERACTION_Y = 0.6;
    private static final double MARKER_TEXT_Y = 1.1;
    private static final double MARKER_MOVE_SQUARED = 0.15 * 0.15;

    private final PlanetInstance planet;
    private final ItemStack panelItem;
    private final Map<Long, List<Integer>> runsByChunk = new HashMap<>();
    private final Map<PanelKey, ActivePanel> panels = new HashMap<>();
    private final Map<PanelKey, PendingPanel> pendingPanels = new HashMap<>();
    private final Map<String, RegionBorder> regionBorders = new HashMap<>();
    private final Map<String, RegionText> regionTexts = new HashMap<>();
    private final Map<UUID, Viewer> viewers = new HashMap<>();

    private List<PlanetBorderOutline.Segment> runs = List.of();
    private Set<String> unlockedSnapshot = Set.of();
    private @Nullable TaskContext task;
    private long tickCount;
    private int displayedUnlockPoints = -1;
    private long displayedBankBalance = -1;
    private boolean packetFailureLogged;
    private boolean asynchronousPanelConstruction = true;
    private volatile boolean closed;
    private long renderGeneration;

    public PlanetBorderEffects(PlanetInstance planet) {
        this.planet = planet;
        this.panelItem = this.createPanelItem();
    }

    public void start() {
        if (!Bukkit.isPrimaryThread()) {
            this.scheduleSync("planet_border_sync", this::start);
            return;
        }
        if (this.task != null || this.closed) return;

        INSTANCE.registerListener(this);
        this.task = this.planet.getPlanetScheduler().schedule(
                "planet_border_update", 
                Tasks.timer(INSTANCE, 0L, UPDATE_TICKS, _ -> this.tick())
        );
        this.refreshBorder();
    }

    public void refreshBorder() {
        if (!Bukkit.isPrimaryThread()) {
            this.scheduleSync("planet_border_refresh", this::refreshBorder);
            return;
        }
        if (this.closed || this.task == null) return;

        // Snapshot Bukkit-dependent state on the server thread. The worker
        // only reads immutable border geometry, region configuration and IDs.
        final PlanetBorder border = this.planet.getBorder();
        final var data = this.planet.getPlanetData();
        final Set<String> unlocked = Set.copyOf(data.getUnlockedRegions());
        final PlanetRegionsConfig config = data.getPlanetConfig().regionsConfig();
        this.unlockedSnapshot = unlocked;
        final long generation = ++this.renderGeneration;

        CompletableFuture.supplyAsync(() -> buildIndex(border, unlocked, config))
                .whenComplete((index, failure) -> {
                    if (this.closed) return;
                    this.scheduleSync("planet_border_apply_index_" + generation, () -> {
                        if (this.closed || generation != this.renderGeneration || !this.planet.getBorder().equals(border))
                            return;

                        if (failure != null) {
                            DEBUG_LOGGER.error(
                                    DebugSourceImpl.PLANET_REGIONS,
                                    "Failed to prepare planet border index asynchronously",
                                    failure
                            );
                            // A failed worker must not leave the client stuck
                            // with an obsolete border indefinitely.
                            this.applyIndex(buildIndex(border, unlocked, config));
                            return;
                        }

                        this.applyIndex(index);
                    });
                });
    }

    public void stopSync() {
        if (!Bukkit.isPrimaryThread()) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_REGIONS,
                    "PlanetBorderEffects.stop() must be called from the primary thread"
            );
            this.scheduleSync("planet_border_stop", this::stopSync);
            return;
        }
        this.closed = true;
        this.renderGeneration++;
        if (this.task != null) {
            this.task.cancel();
            this.task = null;
        }
        INSTANCE.unregisterListener(this);

        for (final Viewer viewer : this.viewers.values()) {
            final Player player = Bukkit.getPlayer(viewer.playerId);
            if (player != null && player.isOnline()) {
                for (final PanelKey key : viewer.visible) {
                    final ActivePanel panel = this.panels.get(key);
                    if (panel != null)
                        this.hidePanel(panel, player);
                }
            }
            this.clearMarkers(viewer);
        }
        this.viewers.clear();
        this.panels.clear();
        for (final var pending : this.pendingPanels.values())
            pending.future().cancel(false);
        this.pendingPanels.clear();
        this.regionBorders.clear();
        this.runsByChunk.clear();
        this.runs = List.of();
        this.regionTexts.clear();
        this.displayedUnlockPoints = -1;
        this.displayedBankBalance = -1;
        this.unlockedSnapshot = Set.of();
    }

    private void scheduleSync(String name, Runnable action) {
        this.planet.getPlanetScheduler().schedule(name, Tasks.sync(INSTANCE, _ -> action.run()));
    }

    private ItemStack createPanelItem() {
        final ItemStack item = new ItemStack(Material.PAPER);
        item.editMeta(meta ->
                meta.setItemModel(this.planet.getPlanetData().getPlanetConfig().borderItemModel())
        );
        return item;
    }

    private void tick() {
        if (!this.unlockedSnapshot.equals(this.planet.getPlanetData().getUnlockedRegions())) {
            // A remote unlock/lock may change the saved regions without directly
            // refreshing this instance's border.
            this.planet.setBorder();
            return;
        }

        this.tickCount += UPDATE_TICKS;
        if (this.tickCount % TEXT_UPDATE_TICKS == 0
                || this.displayedUnlockPoints != this.planet.getPlanetData().getRegionUnlockPoints()
                || this.displayedBankBalance != this.planet.getPlanetData().getBankBalance())
            this.refreshTexts();
        this.panels.entrySet().removeIf(entry -> entry.getValue().viewers.isEmpty()
                && this.tickCount - entry.getValue().emptySince >= IDLE_RETENTION_TICKS);

        final var data = this.planet.getPlanetData();
        for (final Player player : this.planet.getWorldInstance().getBukkitWorld().getPlayers()) {
            final Viewer viewer = this.viewers.computeIfAbsent(player.getUniqueId(), Viewer::new);
            viewer.seenAt = this.tickCount;
            this.updatePlayer(player, viewer, data.isMember(player.getUniqueId(), true));
        }

        final Iterator<Viewer> iterator = this.viewers.values().iterator();
        while (iterator.hasNext()) {
            final Viewer viewer = iterator.next();
            if (viewer.seenAt == this.tickCount) continue;

            final Player player = Bukkit.getPlayer(viewer.playerId);
            for (final PanelKey key : viewer.visible)
                this.releasePanel(player, viewer.playerId, key);
            this.clearMarkers(viewer);
            iterator.remove();
        }

        // Players may move away before detached displays finish constructing.
        // Don't let unclaimed futures exhaust MAX_ACTIVE_PANELS forever.
        this.pendingPanels.entrySet()
                .removeIf(entry ->
                        entry.getValue().future().isDone()
                                && this.tickCount - entry.getValue().createdAt() >= PENDING_RETENTION_TICKS
                );
    }

    private void updatePlayer(Player player, Viewer viewer, boolean member) {
        final Location location = player.getLocation();
        this.updateMarkers(player, viewer, location, member);

        final int centerBand = (int) Math.floor(location.getY() / PANEL_HEIGHT);
        final double yInBand = location.getY() - centerBand * PANEL_HEIGHT;
        int nextBand = yInBand < PANEL_HEIGHT / 2 ? centerBand - 1 : centerBand + 1;

        // Small hysteresis avoids swapping the neighboring slice during jumps.
        if (viewer.centerBand == centerBand) {
            if (viewer.otherBand == centerBand - 1 && yInBand < PANEL_HEIGHT / 2 + 0.5)
                nextBand = centerBand - 1;
            else if (viewer.otherBand == centerBand + 1 && yInBand > PANEL_HEIGHT / 2 - 0.5)
                nextBand = centerBand + 1;
        }

        final double dx = location.getX() - viewer.lastX;
        final double dz = location.getZ() - viewer.lastZ;
        if (viewer.lastRefresh != Long.MIN_VALUE
                && dx * dx + dz * dz < MOVE_REFRESH_SQUARED
                && viewer.centerBand == centerBand && viewer.otherBand == nextBand
                && this.tickCount - viewer.lastRefresh < STATIONARY_REFRESH_TICKS
        ) return;

        viewer.lastX = location.getX();
        viewer.lastZ = location.getZ();
        viewer.centerBand = centerBand;
        viewer.otherBand = nextBand;
        viewer.lastRefresh = this.tickCount;

        final List<Integer> candidates = this.nearbyRuns(location);
        candidates.removeIf(index ->
                this.runs.get(index).distanceSquared(location)
                        > (viewer.selectedRuns.contains(this.runs.get(index))
                        ? EXIT_RADIUS * EXIT_RADIUS : ENTER_RADIUS * ENTER_RADIUS)
        );
        candidates.sort(Comparator.comparingDouble(index ->
                this.runs.get(index).distanceSquared(location)
                        - (viewer.selectedRuns.contains(this.runs.get(index)) ? RETAINED_RUN_PRIORITY : 0)
        ));

        final Set<PanelKey> wanted = new HashSet<>();
        final World world = player.getWorld();
        for (int i = 0; i < Math.min(candidates.size(), MAX_RUNS_PER_PLAYER); i++) {
            final int run = candidates.get(i);
            for (int slice = 0; slice < 2; slice++) {
                final int band = slice == 0 ? centerBand : nextBand;
                final double bottom = band * PANEL_HEIGHT;
                if (bottom + PANEL_HEIGHT > world.getMinHeight() && bottom < world.getMaxHeight())
                    wanted.add(new PanelKey(this.runs.get(run), band));
            }
        }

        final Iterator<PanelKey> iterator = viewer.visible.iterator();
        while (iterator.hasNext()) {
            final PanelKey key = iterator.next();
            if (wanted.contains(key)) continue;

            this.releasePanel(player, viewer.playerId, key);
            iterator.remove();
        }

        for (final PanelKey key : wanted) {
            if (viewer.visible.contains(key)) continue;
            final ActivePanel panel = this.obtainPanel(world, key);
            if (panel == null) {
                if (this.pendingPanels.containsKey(key))
                    viewer.lastRefresh = Long.MIN_VALUE;
                continue;
            }
            try {
                panel.display.show(player);
                panel.viewers.add(viewer.playerId);
                panel.emptySince = Long.MIN_VALUE;
                viewer.visible.add(key);
            } catch (RuntimeException exception) {
                this.logPacketFailure(exception);
                // A partially delivered spawn must not remain client-side.
                this.hidePanel(panel, player);
                // Other viewers may still be using this shared panel.
                if (panel.viewers.isEmpty()) this.panels.remove(key);
            }
        }

        viewer.selectedRuns.clear();
        for (final PanelKey key : viewer.visible)
            viewer.selectedRuns.add(key.run());
    }

    private @Nullable ActivePanel obtainPanel(World world, PanelKey key) {
        ActivePanel panel = this.panels.get(key);
        if (panel != null) return panel;

        final PendingPanel pending = this.pendingPanels.get(key);
        if (pending != null) {
            if (!pending.future().isDone()) return null;
            this.pendingPanels.remove(key);
            // The client may have changed chunks since placement was sampled.
            // Do not spawn a detached display into an unloaded origin chunk.
            if (!world.isChunkLoaded(pending.chunkX(), pending.chunkZ())) return null;
            try {
                panel = new ActivePanel(pending.future().join());
                this.panels.put(key, panel);
                return panel;
            } catch (CompletionException | java.util.concurrent.CancellationException exception) {
                // Detached creation uses Paper internals, which may change
                // their threading assumptions between server versions.
                // Fall back to primary-thread construction if rejected.
                this.asynchronousPanelConstruction = false;
                DEBUG_LOGGER.error(
                        DebugSourceImpl.PLANET_REGIONS,
                        "Async detached border display creation failed; using main-thread fallback",
                        exception
                );
            }
        }

        if (this.panels.size() + this.pendingPanels.size() >= MAX_ACTIVE_PANELS) {
            this.panels.entrySet()
                    .removeIf(entry -> entry.getValue().viewers.isEmpty());

            if (this.panels.size() + this.pendingPanels.size() >= MAX_ACTIVE_PANELS)
                return null;
        }

        final PanelPlacement placement = this.preparePanel(world, key);
        if (placement == null) return null;

        if (this.asynchronousPanelConstruction) {
            final ItemStack item = this.panelItem.clone();
            this.pendingPanels.put(
                    key,
                    new PendingPanel(
                            CompletableFuture.supplyAsync(() -> constructPanel(placement, item)),
                            this.tickCount,
                            placement.location().getBlockX() >> 4,
                            placement.location().getBlockZ() >> 4
                    )
            );
            return null;
        }

        try {
            panel = new ActivePanel(constructPanel(placement, this.panelItem));
            this.panels.put(key, panel);
            return panel;
        } catch (RuntimeException exception) {
            this.logPacketFailure(exception);
            return null;
        }
    }

    private void releasePanel(@Nullable Player player, UUID playerId, PanelKey key) {
        final ActivePanel panel = this.panels.get(key);
        if (panel == null) return;
        if (player != null
                && player.isOnline()
                && player.getWorld().equals(this.planet.getWorldInstance().getBukkitWorld())
        )
            this.hidePanel(panel, player);
        panel.viewers.remove(playerId);
        if (panel.viewers.isEmpty()) panel.emptySince = this.tickCount;
    }

    private void hidePanel(ActivePanel panel, Player player) {
        try {
            panel.display.hide(player);
        } catch (RuntimeException exception) {
            this.logPacketFailure(exception);
        }
    }

    private @Nullable PanelPlacement preparePanel(World world, PanelKey key) {
        final PlanetBorderOutline.Segment run = key.run();
        final double centerX = (run.startX() + run.endX()) / 2;
        final double centerZ = (run.startZ() + run.endZ()) / 2;
        double x = centerX;
        double z = centerZ;
        boolean centered = true;

        // World chunk state is sampled on the primary thread, never by
        // the detached display constructor running in the worker.
        if (!world.isChunkLoaded((int) Math.floor(x) >> 4, (int) Math.floor(z) >> 4)) {
            if (world.isChunkLoaded((int) Math.floor(run.startX()) >> 4,
                    (int) Math.floor(run.startZ()) >> 4)) {
                x = run.startX();
                z = run.startZ();
            } else if (world.isChunkLoaded((int) Math.floor(run.endX()) >> 4,
                    (int) Math.floor(run.endZ()) >> 4)) {
                x = run.endX();
                z = run.endZ();
            } else return null;
            centered = false;
        }

        final float yaw = (float) -Math.atan2(run.endZ() - run.startZ(), run.endX() - run.startX());
        return new PanelPlacement(
                new Location(world, x, key.band() * PANEL_HEIGHT + PANEL_HEIGHT / 2, z),
                (float) (centerX - x), (float) (centerZ - z), yaw,
                (float) run.length(), (float) (run.length() * (centered ? 1 : 2) + 1));
    }

    private static PacketItemDisplay constructPanel(PanelPlacement placement, ItemStack item) {
        return new PacketItemDisplay(
                placement.location(),
                item,
                new Vector3f(placement.translationX(), 0, placement.translationZ()),
                new Quaternionf().rotationY(placement.yaw()),
                new Vector3f(placement.length(), (float) PANEL_HEIGHT, PANEL_DEPTH),
                placement.displayWidth(),
                (float) PANEL_HEIGHT + 1
        );
    }

    private static RenderIndex buildIndex(PlanetBorder border, Set<String> unlocked, PlanetRegionsConfig config) {
        final List<PlanetBorderOutline.Segment> runs = border.getOutline().getSegments();
        final Map<Long, List<Integer>> runsByChunk = new HashMap<>();
        for (int index = 0; index < runs.size(); index++) {
            final var run = runs.get(index);
            final int minX = (int) Math.floor(Math.min(run.startX(), run.endX())) >> 4;
            final int maxX = (int) Math.floor(Math.max(run.startX(), run.endX())) >> 4;
            final int minZ = (int) Math.floor(Math.min(run.startZ(), run.endZ())) >> 4;
            final int maxZ = (int) Math.floor(Math.max(run.startZ(), run.endZ())) >> 4;
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++)
                    runsByChunk.computeIfAbsent(chunkKey(x, z), _ -> new ArrayList<>()).add(index);
            }
        }

        final Map<String, RegionBorder> regionBorders = new HashMap<>();
        for (final PlanetRegionConfig locked : config.getRegions().values()) {
            if (!config.canUnlock(unlocked, locked.id())) continue;
            final Map<Long, List<BoundaryPoint>> edges = new HashMap<>();
            for (final String ownedId : unlocked) {
                for (final var contact : config.getBorderContacts(ownedId, locked.id()))
                    addEdge(edges, new BoundaryPoint(
                            contact.x(), contact.z(), contact.insideX(), contact.insideZ()));
            }
            if (!edges.isEmpty()) regionBorders.put(locked.id(), new RegionBorder(locked, edges));
        }
        return new RenderIndex(runs, runsByChunk, regionBorders);
    }

    private void applyIndex(RenderIndex index) {
        final Set<PlanetBorderOutline.Segment> retained = new HashSet<>(index.runs());
        // Identity is the geometry, not the index in a newly-created outline.
        // Retain unchanged client entities and their viewer subscriptions.
        for (final Viewer viewer : this.viewers.values()) {
            final Player player = Bukkit.getPlayer(viewer.playerId);
            final Iterator<PanelKey> iterator = viewer.visible.iterator();
            while (iterator.hasNext()) {
                final PanelKey key = iterator.next();
                if (retained.contains(key.run())) continue;
                this.releasePanel(player, viewer.playerId, key);
                iterator.remove();
            }
            viewer.selectedRuns.retainAll(retained);
            viewer.lastRefresh = Long.MIN_VALUE;

            for (final String id : List.copyOf(viewer.markers.keySet())) {
                if (!index.regionBorders().containsKey(id))
                    this.removeMarker(viewer, id);
            }
        }

        this.panels.keySet().removeIf(key -> !retained.contains(key.run()));
        this.pendingPanels.entrySet().removeIf(entry -> {
            if (retained.contains(entry.getKey().run())) return false;
            entry.getValue().future().cancel(false);
            return true;
        });

        this.runs = index.runs();
        this.runsByChunk.clear();
        this.runsByChunk.putAll(index.runsByChunk());
        this.regionBorders.clear();
        this.regionBorders.putAll(index.regionBorders());
        this.regionTexts.keySet().retainAll(this.regionBorders.keySet());
        this.refreshTexts();
    }

    private List<Integer> nearbyRuns(Location location) {
        final Set<Integer> indices = new HashSet<>();
        final int x = location.getBlockX();
        final int z = location.getBlockZ();
        for (int cx = (x - EXIT_RADIUS) >> 4; cx <= (x + EXIT_RADIUS) >> 4; cx++) {
            for (int cz = (z - EXIT_RADIUS) >> 4; cz <= (z + EXIT_RADIUS) >> 4; cz++)
                indices.addAll(this.runsByChunk.getOrDefault(chunkKey(cx, cz), List.of()));
        }
        return new ArrayList<>(indices);
    }

    @EventHandler
    public void onPlayerChunkLoad(PlayerChunkLoadEvent event) {
        this.handleClientChunk(event.getPlayer(), event.getChunk().getX(), event.getChunk().getZ());
    }

    @EventHandler
    public void onPlayerChunkUnload(PlayerChunkUnloadEvent event) {
        this.handleClientChunk(event.getPlayer(), event.getChunk().getX(), event.getChunk().getZ());
    }

    private void handleClientChunk(Player player, int chunkX, int chunkZ) {
        if (!Bukkit.isPrimaryThread()) {
            this.scheduleSync(
                    "planet_border_client_chunk",
                    () -> this.invalidateClientChunk(player, chunkX, chunkZ)
            );
            return;
        }
        this.invalidateClientChunk(player, chunkX, chunkZ);
    }

    private void invalidateClientChunk(Player player, int chunkX, int chunkZ) {
        if (!player.getWorld().equals(this.planet.getWorldInstance().getBukkitWorld()))
            return;

        final Viewer viewer = this.viewers.get(player.getUniqueId());
        if (viewer == null) return;

        boolean changed = false;
        final Iterator<PanelKey> iterator = viewer.visible.iterator();
        while (iterator.hasNext()) {
            final PanelKey key = iterator.next();
            final ActivePanel panel = this.panels.get(key);
            if (panel == null || !panel.display.isInChunk(chunkX, chunkZ)) continue;
            iterator.remove();
            panel.viewers.remove(player.getUniqueId());
            if (panel.viewers.isEmpty()) panel.emptySince = this.tickCount;
            changed = true;
        }
        if (changed) viewer.lastRefresh = Long.MIN_VALUE;

        final Iterator<Map.Entry<String, RegionMarker>> markerIterator = viewer.markers.entrySet().iterator();
        while (markerIterator.hasNext()) {
            final Map.Entry<String, RegionMarker> entry = markerIterator.next();
            if (entry.getValue().text.isInChunk(chunkX, chunkZ)) {
                this.removeMarkerEntity(viewer, entry.getValue());
                markerIterator.remove();
            }
        }
    }

    private static void addEdge(Map<Long, List<BoundaryPoint>> edges, BoundaryPoint point) {
        final long key = chunkKey(
                (int) Math.floor(point.x()) >> 4,
                (int) Math.floor(point.z()) >> 4
        );
        edges.computeIfAbsent(key, _ -> new ArrayList<>()).add(point);
    }

    private void refreshTexts() {
        if (this.regionBorders.isEmpty()) return;

        final int points = this.planet.getPlanetData().getRegionUnlockPoints();
        final long bankBalance = this.planet.getPlanetData().getBankBalance();
        this.displayedUnlockPoints = points;
        this.displayedBankBalance = bankBalance;
        for (final var entry : this.regionBorders.entrySet()) {
            final PlanetRegionConfig region = entry.getValue().region;
            final TagResolver[] resolvers = {
                    Placeholder.component("region", region.displayName()),
                    Placeholder.parsed("unlock_points", Integer.toString(points)),
                    Placeholder.parsed("points_cost", Integer.toString(
                            PlanetRegionUnlockRequirements.pointsCost(region))
                    ),
                    Placeholder.parsed("bank_balance", Long.toString(bankBalance)),
                    Placeholder.parsed("bank_cost", Long.toString(
                            PlanetRegionUnlockRequirements.bankCost(region))
                    )
            };

            final RegionText text = new RegionText(
                    ColorUtils.color(
                            PlanetRegionUnlockRequirements.canAfford(region, points, bankBalance)
                                    ? region.memberBorderHologramReadyText()
                                    : region.memberBorderHologramNoPointText(),
                            resolvers
                    ),
                    ColorUtils.color(region.visitorBorderHologramText(), resolvers)
            );
            if (text.equals(this.regionTexts.put(entry.getKey(), text))) continue;

            for (final Viewer viewer : this.viewers.values()) {
                final RegionMarker marker = viewer.markers.get(entry.getKey());
                if (marker == null) continue;
                final Player player = Bukkit.getPlayer(viewer.playerId);
                if (player == null || !player.isOnline()) continue;
                try {
                    marker.text.updateText(player, text.forMember(marker.member));
                } catch (RuntimeException exception) {
                    this.logPacketFailure(exception);
                }
            }
        }
    }

    private void updateMarkers(Player player, Viewer viewer, Location position, boolean member) {
        if (this.regionBorders.isEmpty()) return;
        final World world = player.getWorld();

        for (final var entry : this.regionBorders.entrySet()) {
            final String id = entry.getKey();
            final RegionMarker current = viewer.markers.get(id);
            final BoundaryPoint edge = entry.getValue().nearest(
                    position,
                    current == null
                            ? MARKER_ENTER_RADIUS
                            : MARKER_EXIT_RADIUS
            );
            if (edge == null) {
                this.removeMarker(viewer, id);
                continue;
            }

            final double x = edge.x + MARKER_FRONT_OFFSET * edge.insideX;
            final double z = edge.z + MARKER_FRONT_OFFSET * edge.insideZ;
            if (!world.isChunkLoaded((int) Math.floor(x) >> 4, (int) Math.floor(z) >> 4)) {
                this.removeMarker(viewer, id);
                continue;
            }

            // A blocked member border should still be clickable: the confirm
            // screen explains missing costs and disables its unlock button.
            final boolean actionable = member;
            RegionMarker marker = current;
            if (marker != null && (marker.member != member || marker.actionable != actionable)) {
                this.removeMarker(viewer, id);
                marker = null;
            }

            final Location base = new Location(world, x, position.getY() + MARKER_INTERACTION_Y, z);
            final Location textLocation = base.clone().add(0, MARKER_TEXT_Y, 0);
            if (marker == null) {
                try {
                    viewer.markers.put(
                            id,
                            this.spawnMarker(
                                    player,
                                    this.regionTexts.get(id),
                                    textLocation,
                                    base,
                                    member,
                                    actionable
                            )
                    );
                } catch (RuntimeException exception) {
                    this.logPacketFailure(exception);
                }
                continue;
            }

            if (marker.text.getLocation().distanceSquared(textLocation) <= MARKER_MOVE_SQUARED)
                continue;

            try {
                marker.text.move(player, textLocation);
                if (marker.interaction != null)
                    marker.interaction.teleport(base);
            } catch (RuntimeException exception) {
                this.logPacketFailure(exception);
                this.removeMarker(viewer, id);
            }
        }
    }

    private RegionMarker spawnMarker(
            Player player,
            RegionText texts,
            Location textLocation,
            Location interactionLocation,
            boolean member,
            boolean actionable
    ) {
        final PacketTextDisplay text = new PacketTextDisplay(
                textLocation,
                texts.forMember(member),
                MARKER_TEXT_SCALE,
                MARKER_TEXT_BACKGROUND
        );
        Interaction interaction = null;
        try {
            text.show(player);
            if (actionable) {
                interaction = player.getWorld().spawn(interactionLocation, Interaction.class, entity -> {
                    entity.setPersistent(false);
                    entity.setVisibleByDefault(false);
                    entity.setInteractionWidth(2.4f);
                    entity.setInteractionHeight(2.0f);
                    entity.setResponsive(true);
                });
                player.showEntity(INSTANCE, interaction);
            }
            return new RegionMarker(text, interaction, member, actionable);
        } catch (RuntimeException exception) {
            if (interaction != null) 
                interaction.remove();
            try {
                text.hide(player);
            } catch (RuntimeException cleanup) {
                exception.addSuppressed(cleanup);
            }
            throw exception;
        }
    }

    private void removeMarker(Viewer viewer, String id) {
        final RegionMarker marker = viewer.markers.remove(id);
        if (marker == null) return;
        
        final Player player = Bukkit.getPlayer(viewer.playerId);
        if (player != null && player.isOnline()) {
            try {
                marker.text.hide(player);
            } catch (RuntimeException exception) {
                this.logPacketFailure(exception);
            }
            if (marker.interaction != null) 
                player.hideEntity(INSTANCE, marker.interaction);
        }
        if (marker.interaction != null) 
            marker.interaction.remove();
    }

    private void clearMarkers(Viewer viewer) {
        final Iterator<RegionMarker> iterator = viewer.markers.values().iterator();
        while (iterator.hasNext()) {
            this.removeMarkerEntity(viewer, iterator.next());
            iterator.remove();
        }
    }

    private void removeMarkerEntity(Viewer viewer, RegionMarker marker) {
        final Player player = Bukkit.getPlayer(viewer.playerId);
        if (player != null && player.isOnline()) {
            try {
                marker.text.hide(player);
            } catch (RuntimeException exception) {
                this.logPacketFailure(exception);
            }
            if (marker.interaction != null) player.hideEntity(INSTANCE, marker.interaction);
        }
        if (marker.interaction != null) marker.interaction.remove();
    }

    @EventHandler
    public void onRightClick(PlayerInteractEntityEvent event) {
        final Player player = event.getPlayer();
        if (!player.getWorld().equals(this.planet.getWorldInstance().getBukkitWorld())) return;

        final Viewer viewer = this.viewers.get(player.getUniqueId());
        if (viewer == null) return;

        for (final var entry : viewer.markers.entrySet()) {
            final Interaction interaction = entry.getValue().interaction;
            if (interaction == null || !interaction.equals(event.getRightClicked())) continue;
            event.setCancelled(true);

            final var data = this.planet.getPlanetData();
            if (!data.isMember(player.getUniqueId(), true)
                    || data.getUnlockedRegions().contains(entry.getKey())
            ) {
                this.removeMarker(viewer, entry.getKey());
                return;
            }
            final PlanetRegionConfig region = data.getPlanetConfig()
                    .regionsConfig().getRegions().get(entry.getKey());
            if (region == null
                    || !data.getPlanetConfig().regionsConfig().canUnlock(
                            data.getUnlockedRegions(),
                            entry.getKey()
                    ))
                return;
            if (interaction.getLocation().distanceSquared(player.getLocation()) > 36) return;
            final var prPlayer = INSTANCE.getPlayerManager().getFromCache(player.getUniqueId());
            if (prPlayer != null)
                new PlanetRegionConfirmUnlockGUI(prPlayer, this.planet.getPlanetId(), entry.getKey()).show(player);
            return;
        }
    }

    private void logPacketFailure(RuntimeException exception) {
        if (this.packetFailureLogged) return;
        this.packetFailureLogged = true;
        DEBUG_LOGGER.error(
                DebugSourceImpl.PLANET_REGIONS,
                "Failed to render packet-only planet border for " + this.planet.getPlanetId(),
                exception
        );
    }

    private static long chunkKey(int x, int z) {
        return ((long) x << 32) ^ (z & 0xffffffffL);
    }

    private record PanelKey(PlanetBorderOutline.Segment run, int band) {
    }

    private record PendingPanel(
            CompletableFuture<PacketItemDisplay> future,
            long createdAt,
            int chunkX, int chunkZ
    ) {
    }

    private record PanelPlacement(
            Location location,
            float translationX,
            float translationZ,
            float yaw,
            float length,
            float displayWidth
    ) {
    }

    private record RenderIndex(
            List<PlanetBorderOutline.Segment> runs,
            Map<Long, List<Integer>> runsByChunk,
            Map<String, RegionBorder> regionBorders
    ) {
    }

    private record RegionText(Component member, Component visitor) {
        Component forMember(boolean member) {
            return member ? this.member : this.visitor;
        }
    }

    private record BoundaryPoint(double x, double z, double insideX, double insideZ) {
        double distanceSquared(Location location) {
            final double dx = this.x - location.getX();
            final double dz = this.z - location.getZ();
            return dx * dx + dz * dz;
        }
    }

    private record RegionBorder(PlanetRegionConfig region, Map<Long, List<BoundaryPoint>> edges) {
        @Nullable BoundaryPoint nearest(Location location, double radius) {
            final int minX = (int) Math.floor(location.getX() - radius) >> 4;
            final int maxX = (int) Math.floor(location.getX() + radius) >> 4;
            final int minZ = (int) Math.floor(location.getZ() - radius) >> 4;
            final int maxZ = (int) Math.floor(location.getZ() + radius) >> 4;
            double best = radius * radius;
            BoundaryPoint nearest = null;
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    for (final BoundaryPoint edge : this.edges.getOrDefault(chunkKey(x, z), List.of())) {
                        final double distance = edge.distanceSquared(location);
                        if (distance > best) continue;
                        best = distance;
                        nearest = edge;
                    }
                }
            }
            return nearest;
        }
    }

    @RequiredArgsConstructor
    private static final class ActivePanel {
        private final PacketItemDisplay display;
        private final Set<UUID> viewers = new HashSet<>();
        private long emptySince = Long.MIN_VALUE;
    }

    @RequiredArgsConstructor
    private static final class Viewer {
        private final UUID playerId;
        private final Set<PanelKey> visible = new HashSet<>();
        private final Set<PlanetBorderOutline.Segment> selectedRuns = new HashSet<>();
        private final Map<String, RegionMarker> markers = new HashMap<>();
        private double lastX = Double.NaN;
        private double lastZ = Double.NaN;
        private int centerBand = Integer.MIN_VALUE;
        private int otherBand = Integer.MIN_VALUE;
        private long lastRefresh = Long.MIN_VALUE;
        private long seenAt = Long.MIN_VALUE;
    }

    private record RegionMarker(
            PacketTextDisplay text,
            @Nullable Interaction interaction,
            boolean member,
            boolean actionable
    ) {
    }
}
