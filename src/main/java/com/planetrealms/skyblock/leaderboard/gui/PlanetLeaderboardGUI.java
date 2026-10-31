package com.planetrealms.skyblock.leaderboard.gui;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.IF.pane.OutlinePane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.gui.GUIConfig;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.LeaderboardManager;
import com.planetrealms.skyblock.leaderboard.LeaderboardType;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import com.planetrealms.skyblock.leaderboard.entry.PlanetLeaderboardEntry;
import com.planetrealms.skyblock.leaderboard.gui.config.PlanetLeaderboardGUIConfig;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.builder.ItemBuilder;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import com.planetrealms.text.WordUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlanetLeaderboardGUI extends ConfigChestGUI {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    private final OutlinePane outlinePane;
    private final StaticPane staticPane;

    private final PlanetLeaderboardGUIConfig leaderboardConfig;
    private final @Nullable RemotePlanetData data;
    private final int leaderboardTypeIndex;
    private final @NotNull LeaderboardType leaderboardType;
    private final @NotNull AbstractLeaderboard leaderboard;

    public PlanetLeaderboardGUI(@Nullable RemotePlanetData data, int leaderboardTypeIndex) {
        super("planet_leaderboard");
        this.data = data;
        this.leaderboardTypeIndex = leaderboardTypeIndex;
        this.leaderboardType = LeaderboardType.getPlanetTypes()[leaderboardTypeIndex];

        final LeaderboardManager leaderboardManager = INSTANCE.getLeaderboardManager();
        this.leaderboard = leaderboardManager.getLeaderboard(this.leaderboardType.name());

        this.leaderboardConfig = (PlanetLeaderboardGUIConfig) super.config;
        this.outlinePane = new OutlinePane(9, this.getRows());
        this.staticPane = new StaticPane(9, this.getRows());
        this.outlinePane.applyMask(this.mask);

        this.addResolver(Placeholder.parsed("leaderboard",
                WordUtils.capitalizeFully(this.leaderboard.getLeaderboardName()
                        .replace("PLANET_", "")
                        .replace("_", " "))
        ));

        this.initialize();
    }

    @Override
    protected void fill() {
        int place = 1;
        final List<LeaderboardEntry> entries = this.leaderboard.getTopEntries(this.leaderboardConfig.getMaxLeaderboardEntries());
        for (LeaderboardEntry entry : entries) {
            if (this.outlinePane.getItems().size() == this.leaderboardConfig.getMaxLeaderboardEntries()) break;

            this.outlinePane.addItem(this.getEntry(entry, place));
            place++;
        }

        final Slot slot = Slot.fromIndex(this.leaderboardConfig.getOwnEntrySlot());
        if (this.data != null) {
            final LeaderboardEntry entry = this.leaderboardType == LeaderboardType.PLANET_TOTAL_POINTS ?
                    PlanetLeaderboardEntry.forPlanetPoints(this.data) :
                    PlanetLeaderboardEntry.forPlanetPoints(this.data, PlanetSkillType.fromLeaderboardType(this.leaderboardType));

            place = this.leaderboard.getIndex(entry) + 1;

            this.staticPane.addItem(this.getEntry(entry, place), slot);
        } else
            this.staticPane.addItem(GuiButton.of(this.items.get("no_planet").itemBuilder().builder()), slot);

        this.setButton(
                this.staticPane,
                "switch_skill",
                new TagResolver[0],
                event ->
                        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                                new PlanetLeaderboardGUI(this.getUpdatedData(), this.getNextIndex()).show(event.getWhoClicked())
                        ))
        );

        this.addPane(Slot.fromIndex(0), this.outlinePane);
        this.addPane(Slot.fromIndex(0), this.staticPane);
    }

    private @NotNull GuiItem getEntry(@NotNull LeaderboardEntry entry, int place) {
        if (!(entry instanceof PlanetLeaderboardEntry planetEntry))
            throw new UnsupportedOperationException("Non-planet entry in planet leaderboard");

        final List<String> members = planetEntry.getMembers()
                .stream()
                .map(memberId -> this.leaderboardConfig.getMemberEntry()
                        .replace("<name>", this.playerManager.getPlayerNameByIdSafe(memberId))
                        .replace("<points>", String.valueOf(planetEntry.getContributions().getOrDefault(memberId, 0.0f).intValue()))
                )
                .collect(Collectors.toList());
        if (members.isEmpty())
            members.add("");

        final UUID uuid = entry.getUniqueId();
        final GUIConfig.GUIButton button = this.items.get("entry");
        final ItemBuilder itemBuilder = button.itemBuilder().clone()
                .setTagResolvers(
                        Placeholder.parsed("color", this.leaderboardConfig.getEntryColors().getOrDefault(place, "")),
                        Placeholder.parsed("owner", this.playerManager.getPlayerNameByIdSafe(uuid)),
                        Placeholder.parsed("points", (int) entry.getValue() + ""),
                        Placeholder.parsed("place", place + "")
                )
                .addListReplacement(
                        "<members>",
                        members
                )
                .builder()
                .setToSkull(uuid);

        return GuiButton.of(itemBuilder);
    }

    private int getNextIndex() {
        return (this.leaderboardTypeIndex + 1) % LeaderboardType.getPlanetTypes().length;
    }

    private RemotePlanetData getUpdatedData() {
        if (this.data == null) return null;

        return INSTANCE.getRemotePlanetManager()
                .getPlanetDataByPlanetId(this.data.getPlanetId(), false);
    }
}
