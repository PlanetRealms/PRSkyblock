package com.planetrealms.skyblock.leaderboard.hologram;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.leaderboard.LeaderboardType;
import com.planetrealms.skyblock.leaderboard.config.LeaderboardConfig;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.LocationDataParser;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.scheduler.BukkitTask;
import org.holoeasy.pool.IHologramPool;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class LeaderboardHologramManager extends SavingDataMapManager<LeaderboardHologramData, LeaderboardHologram> {
    @Getter
    private final LeaderboardHologramLinesManager linesManager = new LeaderboardHologramLinesManager();
    private final IHologramPool<LeaderboardHologram> pool = PRSkyblock.INSTANCE.getHoloEasy().startPool(128, false, false);
    private final Set<String> dirtyLeaderboards = ConcurrentHashMap.newKeySet();

    @Getter
    private volatile int planetPage = 0;
    private int elapsedPageSeconds = 0;
    private BukkitTask refreshTask;

    @Getter
    private volatile @NotNull String currentPageLine = "";
    @Getter
    private volatile @NotNull String nextPageLine = "";

    public LeaderboardHologramManager(@NotNull PRSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "leaderboards/hologram_locations.json"),
                new TypeToken<List<LeaderboardHologramData>>() {
                }.getType(),
                false
        );
    }

    public void reload() {
        this.loadAction(false);
    }

    public void markDirty(@NotNull String leaderboardType) {
        this.dirtyLeaderboards.add(leaderboardType);
    }

    public void markAllDirty() {
        this.dirtyLeaderboards.addAll(INSTANCE.getLeaderboardManager().getLeaderboardNames());
    }

    /**
     * Numeric IDs are derived from a sorted snapshot of live holograms.
     * A list and subsequent remove command use the same deterministic ordering.
     */
    public @NotNull List<@NotNull LeaderboardHologram> getOrderedHolograms() {
        final List<LeaderboardHologram> holograms = new ArrayList<>(this.getValues());
        holograms.sort(Comparator
                .comparing((LeaderboardHologram hologram) -> {
                    final Location location = LocationDataParser.toBukkitLocation(hologram.getHologramData().locationData());
                    return location.getWorld() == null ? "" : location.getWorld().getName();
                })
                .thenComparingDouble(hologram -> LocationDataParser.toBukkitLocation(hologram.getHologramData().locationData()).getX())
                .thenComparingDouble(hologram -> LocationDataParser.toBukkitLocation(hologram.getHologramData().locationData()).getY())
                .thenComparingDouble(hologram -> LocationDataParser.toBukkitLocation(hologram.getHologramData().locationData()).getZ())
                .thenComparing(hologram -> hologram.getHologramData().leaderboardType()));
        return List.copyOf(holograms);
    }

    public @Nullable LeaderboardHologram removeHologram(int id) {
        final List<LeaderboardHologram> holograms = this.getOrderedHolograms();
        if (id < 1 || id > holograms.size())
            return null;

        final LeaderboardHologram hologram = holograms.get(id - 1);
        hologram.hide(this.pool);
        this.pool.getHolograms().remove(hologram);
        this.remove(hologram.getHologramData());
        this.saveAction();
        return hologram;
    }

    public int getRemainingPageSeconds() {
        return Math.max(1, this.getPageDurationSeconds() - this.elapsedPageSeconds);
    }

    private int getPageDurationSeconds() {
        final Integer configured = LeaderboardConfig.Planet.HOLOGRAM_PAGE_DURATION_SECONDS.get();
        return configured == null ? 15 : Math.max(1, configured);
    }

    private @NotNull String getPageName(int index) {
        final LeaderboardType page = LeaderboardHologramType.PLANET.getPages().get(index);
        return switch (page) {
            case PLANET_TOTAL_POINTS -> "Total Points";
            case PLANET_MINING -> "Mining";
            case PLANET_FARMING -> "Farming";
            case PLANET_SLAYING -> "Slaying";
            case PLANET_FISHING -> "Fishing";
            default -> page.name();
        };
    }

    private void refreshPageText() {
        final int pageCount = LeaderboardHologramType.PLANET.getPages().size();
        final String currentPage = this.getPageName(this.planetPage);
        final String nextPage = this.getPageName((this.planetPage + 1) % pageCount);
        final String configuredTitle = LeaderboardConfig.Planet.HOLOGRAM_PAGE_TITLE.get();
        final String configuredNext = LeaderboardConfig.Planet.HOLOGRAM_NEXT_PAGE.get();

        this.currentPageLine = ColorUtils.toColoredLegacy(
                (configuredTitle == null ? "<yellow><bold><page></bold> <gray>(<page_number>/<total_pages>)" : configuredTitle)
                        .replace("<page>", currentPage)
                        .replace("<page_number>", String.valueOf(this.planetPage + 1))
                        .replace("<total_pages>", String.valueOf(pageCount))
        );
        this.nextPageLine = ColorUtils.toColoredLegacy(
                (configuredNext == null ? "<gray>Next: <yellow><next_page> <gray>in <aqua><seconds>s" : configuredNext)
                        .replace("<next_page>", nextPage)
                        .replace("<seconds>", String.valueOf(this.getRemainingPageSeconds()))
        );
    }

    @Override
    public boolean add(@NotNull LeaderboardHologramData key, @NotNull LeaderboardHologram value) {
        // A newly created hologram may be the first one on this server. In that case
        // loadSetAction() was never called and the line cache is still empty.
        // Always build the lines before displayLines(), which allocates hologram lines.
        for (String leaderboardName : value.getPages()) {
            if (INSTANCE.getLeaderboardManager().getLeaderboard(leaderboardName) == null)
                return false;
        }

        for (String leaderboardName : value.getPages())
            this.linesManager.refresh(leaderboardName);

        if (!super.add(key, value))
            return false;

        this.refreshPageText();
        value.displayLines();
        value.show(this.pool);
        this.startRefreshTask();
        return true;
    }

    private void startRefreshTask() {
        if (this.refreshTask == null || this.refreshTask.isCancelled())
            this.refreshTask = Bukkit.getScheduler().runTaskTimer(INSTANCE, this::tick, 20L, 20L);
    }

    @Override
    public @NotNull Object getSaveObject() {
        return this.getKeys();
    }

    @Override
    public void loadSetAction(@NotNull Object object) {
        final List<LeaderboardHologramData> locations = (List<LeaderboardHologramData>) object;

        // Location files are loaded asynchronously; hologram entities and their tick task belong on the main thread.
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            Set.copyOf(this.pool.getHolograms()).forEach(hologram -> hologram.hide(this.pool));
            this.pool.getHolograms().clear();
            this.clear();

            this.linesManager.refresh();
            this.planetPage = 0;
            this.elapsedPageSeconds = 0;
            this.refreshPageText();

            for (LeaderboardHologramData data : locations) {
                final LeaderboardHologramType type = LeaderboardHologramType.fromName(data.leaderboardType());
                if (type == null && INSTANCE.getLeaderboardManager().getLeaderboard(data.leaderboardType()) == null)
                    continue;

                // Convert old PLANET_TOTAL_POINTS / PLANET_<SKILL> locations to a rotating planet hologram.
                final LeaderboardHologramData normalized = new LeaderboardHologramData(
                        data.locationData(), type == null ? data.leaderboardType() : type.name()
                );
                this.add(normalized, new LeaderboardHologram(normalized));
            }

            this.startRefreshTask();
        }));
    }

    private void tick() {
        if (!this.dirtyLeaderboards.isEmpty()) {
            final Set<String> changed = Set.copyOf(this.dirtyLeaderboards);
            this.dirtyLeaderboards.removeAll(changed);

            for (String name : changed)
                this.linesManager.refresh(name);

            for (LeaderboardHologram hologram : this.pool.getHolograms()) {
                if (changed.contains(hologram.getCurrentLeaderboardName()))
                    hologram.update();
            }
        }

        final boolean changePage = ++this.elapsedPageSeconds >= this.getPageDurationSeconds();
        if (changePage) {
            this.elapsedPageSeconds = 0;
            this.planetPage = (this.planetPage + 1) % LeaderboardHologramType.PLANET.getPages().size();
        }

        this.refreshPageText();
        for (LeaderboardHologram hologram : this.pool.getHolograms()) {
            if (hologram.getType() != LeaderboardHologramType.PLANET) continue;

            if (changePage)
                hologram.update();
            else
                hologram.updatePageLines();
        }
    }
}
