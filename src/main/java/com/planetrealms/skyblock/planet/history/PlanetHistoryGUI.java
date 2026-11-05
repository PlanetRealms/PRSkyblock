package com.planetrealms.skyblock.planet.history;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.IF.pane.OutlinePane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemoteSeasonalPlanetData;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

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
        for (Map.Entry<Integer, RemoteSeasonalPlanetData> entry : this.data.getSeasonalData().entrySet())
            this.pane.addItem(this.getSeasonButton(entry.getKey(), entry.getValue()));

        this.addPane(Slot.fromIndex(0), this.pane);
    }

    private GuiItem getSeasonButton(int season, @NotNull RemoteSeasonalPlanetData data) {
        return GuiButton.of(this.items.get("season")
                .itemBuilder()
                .clone()
                .setTagResolvers(
                        Placeholder.parsed("season", season + "")
                )
                .builder()
                .hideFlags(),
                event -> {
                    final HumanEntity clicker = event.getWhoClicked();

                    INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                            new PlanetHistorySkillGUI(season, data, PlanetSkillType.MINING).show(clicker)
                    ));
                }
        );
    }
}
