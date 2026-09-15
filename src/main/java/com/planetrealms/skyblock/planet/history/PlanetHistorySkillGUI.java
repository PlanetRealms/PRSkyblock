package com.planetrealms.skyblock.planet.history;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.IF.pane.OutlinePane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.gui.GUIConfig;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import com.planetrealms.skyblock.planet.points.PlanetPoints;
import com.planetrealms.skyblock.planet.points.source.player.PlanetPlayerPointsSkillSource;
import com.planetrealms.skyblock.planet.points.source.player.PlayerPointStats;
import com.planetrealms.skyblock.planet.season.SeasonalPlanetData;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import com.planetrealms.text.WordUtils;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlanetHistorySkillGUI extends ConfigChestGUI {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    private final int season;
    private final @NotNull SeasonalPlanetData data;
    private final @NotNull PlanetSkillType skillType;
    private final @NotNull OutlinePane pane;
    private final @NotNull StaticPane staticPane;

    public PlanetHistorySkillGUI(int season, @NotNull SeasonalPlanetData data, @NotNull PlanetSkillType skillType) {
        super("planet_history_skill");
        this.season = season;
        this.data = data;
        this.skillType = skillType;

        this.pane = new OutlinePane(9, this.getRows());
        this.pane.applyMask(this.mask);

        this.staticPane = new StaticPane(9, this.getRows());

        this.addResolver(Placeholder.parsed("season", String.valueOf(season)));
        this.addResolver(Placeholder.parsed("skill", WordUtils.capitalizeFully(this.skillType.name())));
        this.addResolver(Placeholder.parsed("points", this.data.getPoints().getTotalPoints() + ""));

        this.initialize();
    }

    @Override
    protected void fill() {
        final PlanetPoints planetPoints = this.data.getPoints();
        final PlanetPlayerPointsSkillSource<String, ?> sourceInstance = (PlanetPlayerPointsSkillSource<String, ?>)
                planetPoints.getSource(this.skillType.getSourceType());

        final Map<UUID, Float> points = new HashMap<>();
        for (Map.Entry<String, PlayerPointStats> entry : sourceInstance.getStatsMap().entrySet()) {
            for (Map.Entry<String, Float> statsEntry : entry.getValue().getPointsFromSources().entrySet()) {
                final UUID uuid = UUID.fromString(statsEntry.getKey());
                points.put(uuid, points.getOrDefault(uuid, 0.0f) + statsEntry.getValue());
            }
        }

        final List<LeaderboardEntry> entries = new ArrayList<>();
        for (Map.Entry<UUID, Float> entry : points.entrySet()) {
            final UUID uuid = entry.getKey();

            entries.add(new LeaderboardEntry(uuid, entry.getValue()));
        }

        entries.sort(Collections.reverseOrder(Comparator.comparingDouble(LeaderboardEntry::getValue)));

        for (LeaderboardEntry entry : entries)
            this.pane.addItem(this.getEntryButton(entry));

        final GUIConfig.GUIButton item = this.items.get("change-skill");
        final GuiItem changeGui = GuiButton.of(
                item.itemBuilder().clone()
                        .builder(),
                event ->
                        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                                new PlanetHistorySkillGUI(this.season, this.data, this.skillType.next()).show(event.getWhoClicked())
                        ))
        );

        for (int slot : item.slots())
            this.staticPane.addItem(changeGui, Slot.fromIndex(slot));

        final GUIConfig.GUIButton totalItem = this.items.get("total");
        final GuiItem totalGuiItem = GuiButton.of(totalItem.itemBuilder().builder());
        for (int slot : totalItem.slots())
            this.staticPane.addItem(totalGuiItem, Slot.fromIndex(slot));

        this.addPane(Slot.fromIndex(0), this.pane);
        this.addPane(Slot.fromIndex(0), this.staticPane);
    }

    private GuiItem getEntryButton(@NotNull LeaderboardEntry entry) {
        final UUID uuid = entry.getUniqueId();
        return GuiButton.of(this.items.get("entry").itemBuilder().clone()
                .setTagResolvers(
                        Placeholder.parsed("member", this.playerManager.getPlayerNameByIdSafe(uuid)),
                        Placeholder.parsed("points", entry.getValue() + "")
                )
                .builder()
                .hideFlags()
                .setToSkull(uuid)
        );
    }
}
