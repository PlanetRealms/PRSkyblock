package com.planetrealms.skyblock.planet.region.gui;

import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.planet.region.PlanetRegionLockStatus;
import com.planetrealms.skyblock.planet.region.PlanetRegionProgress;
import com.planetrealms.skyblock.planet.region.PlanetRegionUnlockRequirements;
import com.planetrealms.skyblock.planet.region.PlanetRegionsConfig;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.upgrade.gui.PlanetRegionUnlockGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.requirement.RequirementUtils;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Region territory overview: arrange region icons by their actual X/Z centroids,
 * so players can freely choose an adjacent border instead of following a tree.
 * More regions paginate if the available map slots are exhausted.
 */
public final class PlanetRegionsGUI extends ConfigChestGUI {
    private final PRPlayer player;
    private final UUID planetId;
    private @Nullable StaticPane contentPane;
    private int page;

    public PlanetRegionsGUI(@NotNull PRPlayer player, @NotNull UUID planetId) {
        super("planet_regions");
        this.player = player;
        this.planetId = planetId;
        this.initialize();
    }

    private @NotNull RemotePlanetData getPlanetData() {
        return Objects.requireNonNull(
                INSTANCE.getRemotePlanetManager().getPlanetDataByPlanetId(planetId, false),
                "Planet data unavailable: " + planetId
        );
    }

    @Override
    protected void fill() {
        if (contentPane != null)
            this.getPanes().remove(contentPane);

        contentPane = new StaticPane(9, this.getRows(), Pane.Priority.NORMAL);

        final RemotePlanetData data = getPlanetData();
        final PlanetRegionsConfig config = data.getPlanetConfig().regionsConfig();
        final Set<String> unlocked = data.getUnlockedRegions();
        final List<String> regions = progressionOrder(config);
        final List<Integer> slots = this.radialSlots();
        if (slots.isEmpty())
            throw new IllegalStateException("The planet_regions GUI has no available region slots");

        final int pages = Math.max(1, (regions.size() + slots.size() - 1) / slots.size());
        page = Math.clamp(page, 0, pages - 1);

        final int first = page * slots.size();
        final Map<String, Integer> mapPositions = geographicPositions(
                config,
                regions.subList(first, Math.min(first + slots.size(), regions.size())),
                slots
        );

        for (int i = first; i < Math.min(first + slots.size(), regions.size()); i++) {
            final String id = regions.get(i);
            final PlanetRegionConfig region = config.getRegions().get(id);
            final PlanetRegionLockStatus status = unlocked.contains(id)
                    ? PlanetRegionLockStatus.UNLOCKED
                    : config.canUnlock(unlocked, id)
                            ? PlanetRegionLockStatus.AVAILABLE
                            : PlanetRegionLockStatus.LOCKED;

            final String button = switch (status) {
                case UNLOCKED -> switch (PlanetRegionProgress.completionStatus(region, data)) {
                    case IN_PROGRESS -> "region_unlocked";
                    case MAIN_COMPLETE -> "region_main_complete";
                    case COMPLETE -> "region_complete";
                };
                case AVAILABLE -> !PlanetRegionUnlockRequirements.hasPoints(region, data)
                        ? PlanetRegionUnlockRequirements.bankCost(region) > 0
                                && this.items.containsKey("region_no_point_bank")
                                ? "region_no_point_bank"
                                : "region_no_point"
                        : PlanetRegionUnlockRequirements.areMet(region, data)
                                ? PlanetRegionUnlockRequirements.bankCost(region) > 0
                                        && this.items.containsKey("region_available_bank")
                                        ? "region_available_bank"
                                        : "region_available"
                                : PlanetRegionUnlockRequirements.bankCost(region) > 0
                                        && this.items.containsKey("region_requirements_unmet_bank")
                                        ? "region_requirements_unmet_bank"
                                        : "region_requirements_unmet";
                case LOCKED -> "region_locked";
            };

            final float progress = status == PlanetRegionLockStatus.UNLOCKED
                    ? PlanetRegionProgress.totalProgress(region, data)
                    : 0f;

            final TagResolver[] tags = {
                    Placeholder.component("region", region.displayName()),
                    Placeholder.parsed("region_id", id),
                    Placeholder.parsed("region_number", Integer.toString(i + 1)),
                    Placeholder.parsed("progress", RequirementUtils.formatProgressPercentage(progress)),
                    Placeholder.parsed("main_progress", progressByPeriod(region, data, PlanetRegionProgress.Period.ONCE)),
                    Placeholder.parsed("daily_progress", progressByPeriod(region, data, PlanetRegionProgress.Period.DAILY)),
                    Placeholder.parsed("weekly_progress", progressByPeriod(region, data, PlanetRegionProgress.Period.WEEKLY)),
                    Placeholder.parsed("unlock_points", Integer.toString(data.getRegionUnlockPoints())),
                    Placeholder.parsed("points_cost", Integer.toString(PlanetRegionUnlockRequirements.pointsCost(region))),
                    Placeholder.parsed("bank_cost", Long.toString(PlanetRegionUnlockRequirements.bankCost(region))),
                    Placeholder.parsed("bank_balance", Long.toString(data.getBankBalance()))
            };

            contentPane.addItem(
                    GuiButton.of(
                            this.items.get(button)
                                    .itemBuilder()
                                    .clone()
                                    .addTagResolvers(tags)
                                    .builder(),
                            event -> {
                                event.setCancelled(true);
                                this.openRegion(id, event.getWhoClicked());
                            }
                    ),
                    Slot.fromIndex(mapPositions.get(id))
            );
        }

        if (page > 0)
            this.setButton(contentPane, "previous_page", new TagResolver[0], _ -> {
                page--;
                this.updateDefaults();
            });
        if (page + 1 < pages)
            this.setButton(contentPane, "next_page", new TagResolver[0], _ -> {
                page++;
                this.updateDefaults();
            });

        // Convenient shortcut while standing on this planet. Visitors/players
        // viewing their own map from another world get a harmless hint instead.
        final Player viewer = this.player.getOnlinePlayer();
        final var instance = viewer == null
                ? null
                : INSTANCE.getPlanetManager().getInstanceFromWorld(viewer.getWorld().getName());
        final PlanetRegionConfig current = instance == null
                || !instance.getPlanetId().equals(planetId)
                || !instance.getWorldInstance().getBukkitWorld().equals(viewer.getWorld())
                ? null
                : config.regionAt(viewer.getLocation().getBlockX(), viewer.getLocation().getBlockZ());
        if (current != null && unlocked.contains(current.id()) && this.items.containsKey("current_region")) {
            this.setButton(
                    contentPane,
                    "current_region",
                    new TagResolver[]{Placeholder.component("region", current.displayName())},
                    event -> {
                        event.setCancelled(true);
                        this.openRegion(current.id(), event.getWhoClicked());
                    }
            );
        } else if (this.items.containsKey("current_region_unavailable")) {
            this.setButton(
                    contentPane,
                    "current_region_unavailable",
                    new TagResolver[0],
                    event -> event.setCancelled(true)
            );
        }

        this.addPane(Slot.fromIndex(0), contentPane);
    }

    private void openRegion(String id, HumanEntity viewer) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(
                INSTANCE,
                _ -> {
                    if (!(viewer instanceof Player online) || !online.isOnline()) return;
                    final RemotePlanetData data = this.getPlanetData();
                    final PlanetRegionsConfig config = data.getPlanetConfig().regionsConfig();
                    final PlanetRegionConfig region = config.getRegions().get(id);
                    if (region == null) return;
                    if (data.getUnlockedRegions().contains(id)) {
                        new PlanetRegionUnlockGUI(player, planetId, id).show(viewer);
                    } else if (config.canUnlock(data.getUnlockedRegions(), id)) {
                        // Even if the player cannot yet afford it, show the missing costs
                        // instead of letting the click silently do nothing.
                        new PlanetRegionConfirmUnlockGUI(player, planetId, id).show(viewer);
                    } else {
                        new PlanetRegionUnlockGUI(player, planetId, id).show(viewer);
                    }
                }
        ));
    }

    /**
     * Place region icons geographically in the free inventory slots. Each
     * icon is assigned the nearest unoccupied slot to its real centroid, which
     * preserves directional relationships without forcing a quest tree.
     * A 7x4 inventory is necessarily an approximate representation.
     */
    private static Map<String, Integer> geographicPositions(
            PlanetRegionsConfig config,
            List<String> displayed,
            List<Integer> slots
    ) {
        final Map<String, PlanetRegionsConfig.RegionCenter> centers = config.getRegionCenters();
        double minX = Double.POSITIVE_INFINITY, minZ = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY, maxZ = Double.NEGATIVE_INFINITY;
        for (final var center : centers.values()) {
            minX = Math.min(minX, center.x());
            maxX = Math.max(maxX, center.x());
            minZ = Math.min(minZ, center.z());
            maxZ = Math.max(maxZ, center.z());
        }

        final int minCol = slots.stream().mapToInt(slot -> slot % 9).min().orElse(1);
        final int maxCol = slots.stream().mapToInt(slot -> slot % 9).max().orElse(7);
        final int minRow = slots.stream().mapToInt(slot -> slot / 9).min().orElse(1);
        final int maxRow = slots.stream().mapToInt(slot -> slot / 9).max().orElse(4);
        final double width = Math.max(1.0, maxX - minX);
        final double height = Math.max(1.0, maxZ - minZ);
        final Map<String, Integer> assigned = new HashMap<>();
        final Set<Integer> occupied = new HashSet<>();

        for (final String id : displayed) {
            final PlanetRegionsConfig.RegionCenter center = centers.get(id);
            final double x = minCol + (center.x() - minX) / width * (maxCol - minCol);
            final double z = minRow + (center.z() - minZ) / height * (maxRow - minRow);
            int closest = -1;
            double distance = Double.POSITIVE_INFINITY;
            for (final int slot : slots) {
                if (occupied.contains(slot)) continue;
                final double dx = slot % 9 - x, dz = slot / 9 - z;
                final double candidate = dx * dx + dz * dz;
                if (candidate < distance) {
                    distance = candidate;
                    closest = slot;
                }
            }
            if (closest < 0)
                throw new IllegalStateException("Region map has no free slot for " + id);
            occupied.add(closest);
            assigned.put(id, closest);
        }
        return assigned;
    }

    /**
     * Breadth-first order preserves unlock depth, even when the graph branches.
     * IDs within a depth are sorted so the layout does not depend on HashMap order.
     */
    private static List<String> progressionOrder(PlanetRegionsConfig config) {
        final var ordered = new ArrayList<String>();
        final var seen = new HashSet<String>();
        final var pending = new ArrayDeque<String>();
        pending.add(config.getStartingRegion());

        while (!pending.isEmpty()) {
            final String id = pending.removeFirst();
            if (!seen.add(id)) continue;
            ordered.add(id);

            final var region = config.getRegions().get(id);
            region.unlocksRegions().stream()
                    .sorted()
                    .forEach(pending::addLast);
        }
        return ordered;
    }

    private static String progressByPeriod(
            PlanetRegionConfig region,
            RemotePlanetData data,
            PlanetRegionProgress.Period period
    ) {
        final int count = switch (period) {
            case ONCE -> region.requirements().size();
            case DAILY -> region.dailyChallenges().size();
            case WEEKLY -> region.weeklyChallenges().size();
        };
        return count == 0
                ? "None"
                : RequirementUtils.formatProgressPercentage(
                        PlanetRegionProgress.periodProgress(region, data, period)
                ) + "%";
    }

    private List<Integer> radialSlots() {
        final Set<Integer> reserved = new HashSet<>();

        for (final String key : List.of("previous_page", "next_page"))
            reserved.addAll(this.items.get(key).slots());

        final var slots = new ArrayList<Integer>();
        for (int index = 0; index < this.getRows() * 9; index++) {
            if (mask.isEnabled(index % 9, index / 9) && !reserved.contains(index))
                slots.add(index);
        }

        final int centerX = 4;
        final int centerY = (this.getRows() - 1) / 2;
        slots.sort(Comparator
                .comparingInt((Integer index) ->
                        Math.abs(index % 9 - centerX) + Math.abs(index / 9 - centerY)
                )
                .thenComparingInt(index -> index % 9 < centerX ? 1 : 0)
                .thenComparingInt(index -> Math.abs(index / 9 - centerY))
                .thenComparingInt(index -> index)
        );

        return slots;
    }
}
