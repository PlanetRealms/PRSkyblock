package gg.mylittleplanet.skyblock.planet.history;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.skyblock.gui.ConfigChestInventory;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.season.SeasonalPlanetData;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetHistoryGUI extends ConfigChestInventory {
    private final @NotNull RemotePlanetData data;
    private final @NotNull OutlinePane pane;

    public PlanetHistoryGUI(@NotNull RemotePlanetData data) {
        super("planet_history");
        this.data = data;
        this.pane = new OutlinePane(0, 0, 9, this.getRows());
        this.pane.applyMask(this.mask);

        this.initialize();
    }

    @Override
    protected void fill() {
        for (Map.Entry<Integer, SeasonalPlanetData> entry : this.data.getSeasonalData().entrySet())
            this.pane.addItem(this.getSeasonButton(entry.getKey(), entry.getValue()));

        this.addPane(this.pane);
    }

    private GuiItem getSeasonButton(int season, @NotNull SeasonalPlanetData data) {
        return new GuiItem(this.config.getItems().get("season")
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
