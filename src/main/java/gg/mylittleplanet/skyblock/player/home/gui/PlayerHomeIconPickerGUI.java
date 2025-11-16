package gg.mylittleplanet.skyblock.player.home.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.home.PlayerHome;
import gg.mylittleplanet.skyblock.player.home.config.PlayerHomeConfig.IconPickerGUI;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerHomeIconPickerGUI extends ChestGui {
    private final OutlinePane pane = new OutlinePane(0, 0, 9, getRows(IconPickerGUI.ICONS.get().size()));

    private final @NotNull MLPPlayer player;
    private final @NotNull PlayerHome home;

    public PlayerHomeIconPickerGUI(@NotNull MLPPlayer player, @NotNull PlayerHome home) {
        super(
                getRows(IconPickerGUI.ICONS.get().size()),
                ComponentHolder.of(ColorUtils.color(
                        IconPickerGUI.TITLE.get(),
                        Placeholder.parsed("home_name", home.getName())
                ))
        );

        this.player = player;
        this.home = home;

        this.initialize();
    }

    private static int getRows(int materials) {
        return (int) Math.ceil((double) materials / 9);
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        for (ConfigItemBuilder configBuilder : IconPickerGUI.ICONS.get())
            pane.addItem(this.getIconButton(configBuilder));

        this.addPane(pane);
    }

    private GuiItem getIconButton(ConfigItemBuilder configBuilder) {
        return new GuiItem(configBuilder.clone().builder()
                .hideFlags()
                .build(),
                event -> {
                    event.setCancelled(true);

                    final HumanEntity viewer = event.getWhoClicked();
                    home.setIconMaterial(configBuilder.builder().getMaterial());

                    INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                            new PlayerHomesGUI(player, viewer).show(viewer)
                    ));
                }
        );
    }
}
