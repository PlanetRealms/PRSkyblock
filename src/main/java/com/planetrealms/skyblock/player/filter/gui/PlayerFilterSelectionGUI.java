package com.planetrealms.skyblock.player.filter.gui;

import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.IF.pane.OutlinePane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.filter.PlayerFilter;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlayerFilterSelectionGUI extends ConfigChestGUI {

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    private final OutlinePane filterPane;
    private final StaticPane staticPane;
    private final @NotNull PRPlayer prPlayer;

    public PlayerFilterSelectionGUI(@NotNull PRPlayer prPlayer) {
        super("player_filter_selection");
        this.prPlayer = prPlayer;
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
            final PlayerFilter playerFilter = this.prPlayer.getItemFilters().get(index);
            if (playerFilter == null) {
                this.filterPane.addItem(GuiButton.of(
                        this.items.get("not_created").itemBuilder()
                                .setTagResolvers(
                                        Placeholder.parsed("index", index + "")
                                )
                                .builder(),
                        event -> {
                            final PlayerFilter newFilter = this.prPlayer.getItemFilters()
                                    .computeIfAbsent(index, k -> new PlayerFilter(new ArrayList<>()));
                            this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                                    new PlayerFilterGUI(newFilter).show(event.getWhoClicked())
                            ));
                        }
                ));
                continue;
            }

            if (this.prPlayer.getCurrentItemFilter() == index) {
                this.filterPane.addItem(GuiButton.of(
                                this.items.get("selected").itemBuilder()
                                        .setTagResolvers(
                                                Placeholder.parsed("index", index + "")
                                        )
                                        .builder(),
                                event ->
                                        this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                                                new PlayerFilterGUI(playerFilter).show(event.getWhoClicked())
                                        ))
                        )
                );
                continue;
            }

            this.filterPane.addItem(GuiButton.of(
                    this.items.get("available").itemBuilder()
                            .setTagResolvers(
                                    Placeholder.parsed("index", index + "")
                            )
                            .builder(),
                    event -> {
                        if (event.isShiftClick()) {
                            this.prPlayer.setCurrentItemFilter(index);
                            this.updateDefaults();
                            return;
                        }

                        this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                                new PlayerFilterGUI(playerFilter).show(event.getWhoClicked())
                        ));
                    }
            ));
        }

        this.setButton(
                this.staticPane,
                "reset",
                new TagResolver[0],
                event -> {
                    this.prPlayer.setCurrentItemFilter(0);
                    this.updateDefaults();
                }
        );

        this.addPane(Slot.fromIndex(0), this.filterPane);
        this.addPane(Slot.fromIndex(0), this.staticPane);
    }
}
