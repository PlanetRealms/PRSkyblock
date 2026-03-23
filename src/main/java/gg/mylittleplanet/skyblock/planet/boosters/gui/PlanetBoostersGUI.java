package gg.mylittleplanet.skyblock.planet.boosters.gui;

import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.NumberUtils;
import gg.mylittleplanet.skyblock.booster.BoosterManager;
import gg.mylittleplanet.skyblock.booster.BoosterType;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetBoostersGUI extends ConfigChestGUI {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final BoosterManager boosterManager = INSTANCE.getBoosterManager();

    private final StaticPane staticPane;
    private final @NotNull RemotePlanetData planetData;

    public PlanetBoostersGUI(@NotNull RemotePlanetData planetData) {
        super("planet_boosters");
        this.staticPane = new StaticPane(9, this.getRows());
        this.planetData = planetData;
        this.initialize();
    }

    @Override
    protected void fill() {

        this.setButton(
                this.staticPane,
                "info",
                new TagResolver[] {
                        Placeholder.parsed("sell_booster", String.valueOf(NumberUtils.roundBy(this.boosterManager.getPlanetBooster(this.planetData.getPlanetId(), BoosterType.SELL), 2))),
                        Placeholder.parsed("xp_booster", String.valueOf(NumberUtils.roundBy(this.boosterManager.getPlanetBooster(this.planetData.getPlanetId(), BoosterType.EXP), 2)))
                },
                event -> {}
        );

        this.setButton(
                this.staticPane,
                "sell_booster",
                new TagResolver[0],
                event -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> new PlanetBoosterListGUI(planetData, BoosterType.SELL).show(event.getWhoClicked())))
        );

        this.setButton(
                this.staticPane,
                "xp_booster",
                new TagResolver[0],
                event -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> new PlanetBoosterListGUI(planetData, BoosterType.EXP).show(event.getWhoClicked())))
        );

        this.addPane(Slot.fromIndex(0), this.staticPane);
    }
}
