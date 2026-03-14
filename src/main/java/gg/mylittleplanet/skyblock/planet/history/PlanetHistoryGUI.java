package gg.mylittleplanet.skyblock.planet.history;

import gg.mylittleplanet.toolkit.gui.button.GuiButton;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.season.SeasonalPlanetData;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetHistoryGUI extends ConfigChestGUI {
    private final @NotNull RemotePlanetData data;
    private final @NotNull OutlinePane pane;

    public PlanetHistoryGUI(@NotNull RemotePlanetData data) {
        super("planet_history");
        this.data = data;
        this.pane = new OutlinePane(9, this.getRows());
        this.pane.applyMask(this.mask);

        this.initialize();
    }

    @Override
    protected void fill() {
        for (Map.Entry<Integer, SeasonalPlanetData> entry : this.data.getSeasonalData().entrySet())
            this.pane.addItem(this.getSeasonButton(entry.getKey(), entry.getValue()));

        this.addPane(Slot.fromIndex(0), this.pane);
    }

    private GuiButton getSeasonButton(int season, @NotNull SeasonalPlanetData data) {
        return new GuiButton(this.items.get("season")
                .itemBuilder()
                .clone()
                .setTagResolvers(
                        Placeholder.parsed("season", season + "")
                )
                .builder()
                .hideFlags()
                .build(),
                event -> {
                    final HumanEntity clicker = event.getWhoClicked();

                    INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                            new PlanetHistorySkillGUI(season, data, PlanetSkillType.MINING).show(clicker)
                    ));
                }
        );
    }
}
