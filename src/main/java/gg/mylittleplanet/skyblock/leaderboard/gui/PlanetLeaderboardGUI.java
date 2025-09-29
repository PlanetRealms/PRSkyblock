package gg.mylittleplanet.skyblock.leaderboard.gui;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.gui.GUIConfig;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardEntry;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardManager;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardType;
import gg.mylittleplanet.skyblock.leaderboard.gui.config.LeaderboardGUIConfig;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.toolkit.builder.ItemBuilder;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.apache.commons.lang.WordUtils;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.net.URL;
import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetLeaderboardGUI extends ConfigChestGUI {

    private final OutlinePane outlinePane;
    private final StaticPane staticPane;
    private final LeaderboardManager leaderboardManager = INSTANCE.getLeaderboardManager();

    private final LeaderboardGUIConfig leaderboardConfig;
    private final @Nullable RemotePlanetData data;
    private final int leaderboardTypeIndex;
    private final @NotNull LeaderboardType leaderboardType;

    public PlanetLeaderboardGUI(@Nullable RemotePlanetData data, int leaderboardTypeIndex) {
        super("planet_leaderboard",
                Placeholder.parsed("leaderboard",
                        WordUtils.capitalizeFully(LeaderboardType.getPlanetTypes()[leaderboardTypeIndex].name()
                                .replace("PLANET_", "")
                                .replace("_", " "))
                )
        );
        this.data = data;
        this.leaderboardTypeIndex = leaderboardTypeIndex;
        this.leaderboardType = LeaderboardType.getPlanetTypes()[leaderboardTypeIndex];

        this.leaderboardConfig = (LeaderboardGUIConfig) super.config;
        this.outlinePane = new OutlinePane(0, 0, 9, this.getRows());
        this.staticPane = new StaticPane(0, 0, 9, this.getRows());
        this.outlinePane.applyMask(this.mask);

        this.initialize();
    }

    @Override
    protected void fill() {
        int place = 1;
        final List<LeaderboardEntry> entries = this.leaderboardManager.getLeaderboard(this.leaderboardType);
        for (LeaderboardEntry entry : entries) {
            if (this.outlinePane.getItems().size() == this.leaderboardConfig.getMaxLeaderboardEntries()) break;

            this.outlinePane.addItem(this.getEntry(entry, place));
            place++;
        }

        final Slot slot = Slot.fromIndex(this.leaderboardConfig.getOwnEntrySlot());
        if (this.data != null) {
            final LeaderboardEntry entry = this.leaderboardType == LeaderboardType.PLANET_TOTAL_POINTS ?
                    LeaderboardEntry.forPlanetPoints(this.data) :
                    LeaderboardEntry.forPlanetPoints(this.data, PlanetSkillType.fromLeaderboardType(this.leaderboardType));

            place = this.leaderboardManager.getIndex(this.leaderboardType, entry) + 1;

            this.staticPane.addItem(this.getEntry(entry, place), slot);
        }else
            this.staticPane.addItem(new GuiItem(this.leaderboardConfig.getItems().get("no_planet").itemBuilder().build()), slot);

        this.setButton(
                this.staticPane,
                "switch_skill",
                new TagResolver[] {
                        Placeholder.parsed("leaderboard_type", WordUtils.capitalizeFully(this.leaderboardType.name()
                                .replace("PLANET_", "")
                                .replace("_", " ")
                        ))
                },
                event ->
                        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                                new PlanetLeaderboardGUI(this.data, this.getNextIndex()).show(event.getWhoClicked())
                        ))
        );

        this.addPane(this.outlinePane);
        this.addPane(this.staticPane);
    }

    private @NotNull GuiItem getEntry(@NotNull LeaderboardEntry entry, int place) {
        final GUIConfig.GUIButton button = this.leaderboardConfig.getItems().get("entry");
        final ItemBuilder itemBuilder = button.itemBuilder().clone()
                .setTagResolvers(
                        Placeholder.parsed("owner", entry.name()),
                        Placeholder.parsed("points", (int)entry.value() + ""),
                        Placeholder.parsed("place", place + "")
                )
                .builder();

        final URL url = INSTANCE.getPlayerManager().getPlayerTexture(entry.uniqueId());
        final ItemStack itemStack;
        if (url == null)
            itemStack = itemBuilder.build();
        else
            itemStack = itemBuilder.buildToSkull(url);

        return new GuiItem(itemStack);
    }

    private int getNextIndex() {
        return (this.leaderboardTypeIndex + 1) % LeaderboardType.getPlanetTypes().length;
    }
}
