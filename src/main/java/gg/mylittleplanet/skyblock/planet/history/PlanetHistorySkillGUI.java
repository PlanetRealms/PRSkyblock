package gg.mylittleplanet.skyblock.planet.history;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.gui.ConfigChestInventory;
import gg.mylittleplanet.skyblock.gui.GUIConfig;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardEntry;
import gg.mylittleplanet.skyblock.planet.points.PlanetPoints;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlanetPlayerPointsSkillSource;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlayerPointStats;
import gg.mylittleplanet.skyblock.planet.season.SeasonalPlanetData;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.apache.commons.lang.WordUtils;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetHistorySkillGUI extends ConfigChestInventory {
    private final int season;
    private final @NotNull SeasonalPlanetData data;
    private final @NotNull PlanetSkillType skillType;
    private final @NotNull OutlinePane pane;
    private final @NotNull StaticPane staticPane;

    public PlanetHistorySkillGUI(int season, @NotNull SeasonalPlanetData data, @NotNull PlanetSkillType skillType) {
        super("planet_history_skill", Placeholder.parsed("season", String.valueOf(season)));
        this.season = season;
        this.data = data;
        this.skillType = skillType;

        this.pane = new OutlinePane(0, 0, 9, this.getRows());
        this.pane.applyMask(this.mask);

        this.staticPane = new StaticPane(0, 0, 9, this.getRows());

        this.initialize();
    }

    @Override
    protected void fill() {
        final PlanetPoints planetPoints = this.data.points();
        final PlanetPlayerPointsSkillSource<String, ?> sourceInstance = (PlanetPlayerPointsSkillSource<String, ?>)
                planetPoints.getSource(this.skillType.getSourceType());

        final Map<UUID, Integer> points = new HashMap<>();
        for (Map.Entry<String, PlayerPointStats> entry : sourceInstance.getStatsMap().entrySet()) {
            for (Map.Entry<String, Integer> statsEntry : entry.getValue().getPointsFromSources().entrySet()) {
                final UUID uuid = UUID.fromString(statsEntry.getKey());
                points.put(uuid, points.getOrDefault(uuid, 0) + statsEntry.getValue());
            }
        }

        final List<LeaderboardEntry> entries = new ArrayList<>();
        for (Map.Entry<UUID, Integer> entry : points.entrySet()) {
            final UUID uuid = entry.getKey();
            final String name = INSTANCE.getPlayerManager().getPlayerNameById(uuid);
            if (name == null) continue;

            entries.add(new LeaderboardEntry(uuid, name, entry.getValue(), null));
        }

        entries.sort(Collections.reverseOrder(Comparator.comparingLong(LeaderboardEntry::value)));

        for (LeaderboardEntry entry : entries)
            this.pane.addItem(this.getEntryButton(entry));

        final GUIConfig.GUIButton item = this.config.getItems().get("change-skill");
        this.staticPane.addItem(new GuiItem(item.itemBuilder().clone()
                        .setTagResolvers(
                                Placeholder.parsed("skill", WordUtils.capitalizeFully(this.skillType.name())))
                        .build(), event ->
                        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                                new PlanetHistorySkillGUI(this.season, this.data, this.skillType.next()).show(event.getWhoClicked())
                        ))
                ),
                Slot.fromIndex(item.slot())
        );

        final GUIConfig.GUIButton totalItem = this.config.getItems().get("total");
        this.staticPane.addItem(
                new GuiItem(totalItem.itemBuilder().clone()
                        .setTagResolvers(
                                Placeholder.parsed("points", planetPoints.getTotalPoints() + "")
                        )
                        .build()
                ),
                Slot.fromIndex(totalItem.slot())
        );

        this.addPane(this.pane);
        this.addPane(this.staticPane);
    }

    private GuiItem getEntryButton(@NotNull LeaderboardEntry entry) {
        return new GuiItem(this.config.getItems().get("entry").itemBuilder().clone()
                .setTagResolvers(
                        Placeholder.parsed("member", entry.name()),
                        Placeholder.parsed("points", entry.value() + "")
                )
                .builder()
                .hideFlags()
                .buildToSkull(entry.uniqueId()));
    }
}
