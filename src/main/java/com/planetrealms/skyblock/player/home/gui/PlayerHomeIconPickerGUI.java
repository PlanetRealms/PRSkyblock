package com.planetrealms.skyblock.player.home.gui;

import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.home.PlayerHome;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlayerHomeIconPickerGUI extends ConfigChestGUI {
    private final StaticPane pane = new StaticPane(9, this.getRows(), Pane.Priority.HIGH);

    private final @NotNull PRPlayer player;
    private final @NotNull PlayerHome home;

    public PlayerHomeIconPickerGUI(@NotNull PRPlayer player, @NotNull PlayerHome home) {
        super("home_icon_picker");

        this.player = player;
        this.home = home;

        this.addResolver(Placeholder.parsed("home_name", home.getName()));

        this.initialize();
    }

    @Override
    protected void fill() {
        this.pane.clear();

        this.items.forEach((name, button) ->
                this.setButton(this.pane, name, new TagResolver[0], event -> {
                    final HumanEntity viewer = event.getWhoClicked();
                    this.home.setIcon(button.itemBuilder().builder().getMaterial());

                    INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                            new PlayerHomesGUI(this.player, viewer).show(viewer)
                    ));
                })
        );

        this.addPane(Slot.fromIndex(0), this.pane);
    }
}
