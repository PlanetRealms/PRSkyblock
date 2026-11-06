package com.planetrealms.skyblock.planet.boosters.gui;

import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.NumberUtils;
import com.planetrealms.skyblock.booster.BoosterManager;
import com.planetrealms.protocol.booster.BoosterType;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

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
                        Placeholder.parsed("sell_booster", String.valueOf(NumberUtils.roundBy(this.boosterManager.getMultiplier(BoosterType.SELL, this.planetData.getBoosters()), 2))),
                        Placeholder.parsed("xp_booster", String.valueOf(NumberUtils.roundBy(this.boosterManager.getMultiplier(BoosterType.EXP, this.planetData.getBoosters()), 2))),
                        Placeholder.parsed("egg_hatch_booster", String.valueOf(NumberUtils.roundBy(this.boosterManager.getMultiplier(BoosterType.PET_EGG_HATCH_SPEED, this.planetData.getBoosters()), 2)))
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

        if (this.items.containsKey("egg_hatch_booster"))
            this.setButton(
                    this.staticPane,
                    "egg_hatch_booster",
                    new TagResolver[0],
                    event -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                            new PlanetBoosterListGUI(planetData, BoosterType.PET_EGG_HATCH_SPEED).show(event.getWhoClicked())
                    ))
            );

        this.addPane(Slot.fromIndex(0), this.staticPane);
    }
}
