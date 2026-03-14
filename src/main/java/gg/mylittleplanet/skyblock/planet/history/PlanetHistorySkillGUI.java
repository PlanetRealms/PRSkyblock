package gg.mylittleplanet.skyblock.planet.history;

import gg.mylittleplanet.toolkit.gui.button.GuiButton;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.gui.GUIConfig;
import gg.mylittleplanet.skyblock.leaderboard.entry.LeaderboardEntry;
import gg.mylittleplanet.skyblock.planet.points.PlanetPoints;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlanetPlayerPointsSkillSource;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlayerPointStats;
import gg.mylittleplanet.skyblock.planet.season.SeasonalPlanetData;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.apache.commons.lang.WordUtils;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetHistorySkillGUI extends ConfigChestGUI {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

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

        final Map<UUID, Double> points = new HashMap<>();
        for (Map.Entry<String, PlayerPointStats> entry : sourceInstance.getStatsMap().entrySet()) {
            for (Map.Entry<String, Double> statsEntry : entry.getValue().getPointsFromSources().entrySet()) {
                final UUID uuid = UUID.fromString(statsEntry.getKey());
                points.put(uuid, points.getOrDefault(uuid, 0.0) + statsEntry.getValue());
            }
        }

        final List<LeaderboardEntry> entries = new ArrayList<>();
        for (Map.Entry<UUID, Double> entry : points.entrySet()) {
            final UUID uuid = entry.getKey();

            entries.add(new LeaderboardEntry(uuid, entry.getValue()));
        }

        entries.sort(Collections.reverseOrder(Comparator.comparingDouble(LeaderboardEntry::getValue)));

        for (LeaderboardEntry entry : entries)
            this.pane.addItem(this.getEntryButton(entry));

        final GUIConfig.GUIButton item = this.items.get("change-skill");
        final GuiButton changeGui = new GuiButton(item.itemBuilder().clone()
                .build(), event ->
                INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                        new PlanetHistorySkillGUI(this.season, this.data, this.skillType.next()).show(event.getWhoClicked())
                ))
        );

        for (int slot : item.slots())
            this.staticPane.addItem(changeGui, Slot.fromIndex(slot));

        final GUIConfig.GUIButton totalItem = this.items.get("total");
        final GuiButton totalGuiItem = new GuiButton(totalItem.itemBuilder().clone().build());
        for (int slot : totalItem.slots())
            this.staticPane.addItem(totalGuiItem, Slot.fromIndex(slot));

        this.addPane(Slot.fromIndex(0), this.pane);
        this.addPane(Slot.fromIndex(0), this.staticPane);
    }

    private GuiButton getEntryButton(@NotNull LeaderboardEntry entry) {
        final UUID uuid = entry.getUniqueId();
        return new GuiButton(this.items.get("entry").itemBuilder().clone()
                .setTagResolvers(
                        Placeholder.parsed("member", this.playerManager.getPlayerNameByIdSafe(uuid)),
                        Placeholder.parsed("points", entry.getValue() + "")
                )
                .builder()
                .hideFlags()
                .buildToSkull(uuid));
    }
}
