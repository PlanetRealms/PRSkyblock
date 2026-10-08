package com.planetrealms.skyblock.leaderboard;

import com.planetrealms.commons.data.DataMapManager;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.leaderboard.custom.CustomLeaderboardType;
import com.planetrealms.skyblock.leaderboard.impl.CustomLeaderboard;
import com.planetrealms.skyblock.leaderboard.impl.PlanetSkillLeaderboard;
import com.planetrealms.skyblock.leaderboard.impl.PlanetTotalPointsLeaderboard;
import com.planetrealms.skyblock.leaderboard.impl.PlayerCurrencyLeaderboard;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Owns all ranked leaderboard data and the user-facing views composed from it.
 *
 * <p>A ranked leaderboard represents one sortable value, such as planet mining
 * points or player money. A {@link LeaderboardView} combines one or more of
 * those rankings into the thing a player actually sees. This keeps ranking
 * updates independent from hologram/GUI navigation and makes adding another
 * view a small registration change.</p>
 */
public class LeaderboardManager extends DataMapManager<String, AbstractLeaderboard> {
    public static final @NotNull String PLANET_VIEW = "PLANET";
    public static final @NotNull String PLAYER_MONEY_VIEW = "PLAYER_MONEY";

    private final @NotNull Map<@NotNull String, @NotNull LeaderboardView> views = new LinkedHashMap<>();
    private final @NotNull AtomicBoolean hologramUpdateScheduled = new AtomicBoolean();

    public void loadAction() {
        this.clear();

        // Stars still keep an internal ranking for compatibility with existing
        // economy update paths, but only Money is exposed as a player view.
        this.addLeaderboard(new PlayerCurrencyLeaderboard(PREconomyType.MONEY));
        this.addLeaderboard(new PlayerCurrencyLeaderboard(PREconomyType.STARS));

        this.addLeaderboard(new PlanetTotalPointsLeaderboard());
        for (PlanetSkillType skillType : PlanetSkillType.values())
            this.addLeaderboard(new PlanetSkillLeaderboard(skillType));

        for (CustomLeaderboardType leaderboardType : INSTANCE.getCustomLeaderboardTypeManager().getValues())
            this.addLeaderboard(new CustomLeaderboard(leaderboardType));

        this.getValues().forEach(AbstractLeaderboard::reload);
        this.rebuildViews();
    }

    public void reload() {
        this.loadAction();
        INSTANCE.getLeaderboardHologramManager().reload();
    }

    public @Nullable AbstractLeaderboard getLeaderboard(@NotNull String leaderboardType) {
        return this.get(leaderboardType);
    }

    public @NotNull AbstractLeaderboard getPlayerCurrencyLeaderboard(@NotNull PREconomyType economyType) {
        return this.getRequiredLeaderboard("PLAYER_" + economyType.name());
    }

    public @NotNull AbstractLeaderboard getPlanetTotalPointsLeaderboard() {
        return this.getRequiredLeaderboard("PLANET_TOTAL_POINTS");
    }

    public @NotNull AbstractLeaderboard getPlanetSkillLeaderboard(@NotNull PlanetSkillType skillType) {
        return this.getRequiredLeaderboard("PLANET_" + skillType.name());
    }

    /**
     * Resolves both the new view names and legacy single-page leaderboard names.
     *
     * <p>Legacy planet holograms are transparently migrated to the PLANET view.
     * Legacy player currency holograms are migrated to the only public player
     * view currently exposed: PLAYER_MONEY.</p>
     */
    public @Nullable LeaderboardView getLeaderboardView(@NotNull String name) {
        final LeaderboardView exactView = this.views.get(name);
        if (exactView != null)
            return exactView;

        final String normalized = name.toUpperCase(Locale.ROOT);
        final LeaderboardView normalizedView = this.views.get(normalized);
        if (normalizedView != null)
            return normalizedView;

        if (normalized.startsWith("PLANET_") && this.getLeaderboard(normalized) != null)
            return this.views.get(PLANET_VIEW);

        if (normalized.equals("PLAYER_MONEY") || normalized.equals("PLAYER_STARS"))
            return this.views.get(PLAYER_MONEY_VIEW);

        return null;
    }

    public @NotNull LeaderboardView getRequiredLeaderboardView(@NotNull String name) {
        final LeaderboardView view = this.getLeaderboardView(name);
        if (view == null)
            throw new IllegalStateException("Leaderboard view is not registered: " + name);

        return view;
    }

    public @Nullable String resolveLeaderboardViewName(@NotNull String name) {
        final LeaderboardView view = this.getLeaderboardView(name);
        return view == null ? null : view.name();
    }

    public @NotNull Collection<@NotNull String> getLeaderboardViewNames() {
        return List.copyOf(this.views.keySet());
    }

    public @NotNull Collection<@NotNull String> getLeaderboardNames() {
        return this.getKeys();
    }

    public @NotNull Collection<@NotNull AbstractLeaderboard> getLeaderboards() {
        return this.getValues();
    }

    /**
     * Registers a user-facing composition of one or more ranked leaderboards.
     */
    public void registerView(
            @NotNull String name,
            @NotNull List<@NotNull AbstractLeaderboard> pages
    ) {
        this.views.put(name, new LeaderboardView(name, pages));
    }

    /**
     * Coalesces mutations into one sync hologram refresh.
     */
    public void updateHolograms() {
        if (!this.hologramUpdateScheduled.compareAndSet(false, true))
            return;

        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            // Reset before rendering so a mutation that happens during the
            // refresh can schedule one more pass instead of being swallowed.
            this.hologramUpdateScheduled.set(false);

            DEBUG_LOGGER.debug(
                    DebugSourceImpl.LEADERBOARDS,
                    "Updating leaderboard holograms"
            );
            INSTANCE.getLeaderboardHologramManager().updateHolograms();
        }));
    }

    private void addLeaderboard(@NotNull AbstractLeaderboard leaderboard) {
        this.add(leaderboard.getLeaderboardName(), leaderboard);
    }

    private void rebuildViews() {
        this.views.clear();

        final List<AbstractLeaderboard> planetPages = new ArrayList<>();
        planetPages.add(this.getPlanetTotalPointsLeaderboard());
        for (PlanetSkillType skillType : PlanetSkillType.values())
            planetPages.add(this.getPlanetSkillLeaderboard(skillType));

        this.registerView(PLANET_VIEW, planetPages);
        this.registerView(
                PLAYER_MONEY_VIEW,
                List.of(this.getPlayerCurrencyLeaderboard(PREconomyType.MONEY))
        );

        for (CustomLeaderboardType customType : INSTANCE.getCustomLeaderboardTypeManager().getValues()) {
            final String name = customType.getLeaderboardType();
            if (this.views.containsKey(name))
                continue;

            final AbstractLeaderboard leaderboard = this.getLeaderboard(name);
            if (leaderboard != null)
                this.registerView(name, List.of(leaderboard));
        }
    }

    private @NotNull AbstractLeaderboard getRequiredLeaderboard(@NotNull String name) {
        final AbstractLeaderboard leaderboard = this.getLeaderboard(name);
        if (leaderboard == null)
            throw new IllegalStateException("Leaderboard is not registered: " + name);

        return leaderboard;
    }
}
