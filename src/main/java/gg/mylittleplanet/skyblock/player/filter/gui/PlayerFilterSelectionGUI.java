package gg.mylittleplanet.skyblock.player.filter.gui;

import gg.mylittleplanet.toolkit.gui.button.GuiButton;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.filter.PlayerFilter;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerFilterSelectionGUI extends ConfigChestGUI {

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    private final OutlinePane filterPane;
    private final StaticPane staticPane;
    private final @NotNull MLPPlayer mlpPlayer;
    public PlayerFilterSelectionGUI(@NotNull MLPPlayer mlpPlayer) {
        super("player_filter_selection");
        this.mlpPlayer = mlpPlayer;
        this.filterPane = new OutlinePane(9, this.getRows());
        this.filterPane.applyMask(this.mask);
        this.staticPane = new StaticPane(9, this.getRows());

        this.initialize();
    }

    @Override
    protected void fill() {
        this.filterPane.clear();
        for (int i = 1; i <= 9; i++) {
            final int index = i;
            final PlayerFilter playerFilter = this.mlpPlayer.getItemFilters().get(index);
            if (playerFilter == null) {
                this.filterPane.addItem(new GuiButton(this.items.get("not_created").itemBuilder()
                        .setTagResolvers(
                                Placeholder.parsed("index", index + "")
                        )
                        .build(), event -> {
                    final PlayerFilter newFilter = this.mlpPlayer.getItemFilters()
                            .computeIfAbsent(index, k -> new PlayerFilter(new ArrayList<>()));
                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                            new PlayerFilterGUI(newFilter).show(event.getWhoClicked())
                    ));
                }));
                continue;
            }

            if (this.mlpPlayer.getCurrentItemFilter() == index) {
                this.filterPane.addItem(new GuiButton(this.items.get("selected").itemBuilder()
                        .setTagResolvers(
                                Placeholder.parsed("index", index + "")
                        )
                        .build(), event ->
                        this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                                new PlayerFilterGUI(playerFilter).show(event.getWhoClicked())
                        ))));
                continue;
            }

            this.filterPane.addItem(new GuiButton(this.items.get("available").itemBuilder()
                    .setTagResolvers(
                            Placeholder.parsed("index", index + "")
                    )
                    .build(), event -> {
                if (event.isShiftClick()) {
                    this.mlpPlayer.setCurrentItemFilter(index);
                    this.updateDefaults();
                    return;
                }

                this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                        new PlayerFilterGUI(playerFilter).show(event.getWhoClicked())
                ));
            }));
        }

        this.setButton(
                this.staticPane,
                "reset",
                new TagResolver[0],
                event -> {
                    this.mlpPlayer.setCurrentItemFilter(0);
                    this.updateDefaults();
                }
        );

        this.addPane(Slot.fromIndex(0), this.filterPane);
        this.addPane(Slot.fromIndex(0), this.staticPane);
    }
}
