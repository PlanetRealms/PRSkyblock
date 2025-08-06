package gg.mylittleplanet.skyblock.player.home.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.config.PlayerConfig;
import gg.mylittleplanet.skyblock.player.home.PlayerHome;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;

public class PlayerHomeManageGUI extends ChestGui {
    private final StaticPane pane = new StaticPane(0, 0, 9, 1);

    private final @NotNull MLPPlayer player;
    private final @NotNull PlayerHome home;

    public PlayerHomeManageGUI(@NotNull MLPPlayer player, @NotNull PlayerHome home) {
        super(1, ComponentHolder.of(ColorUtils.color(
                PlayerConfig.Home.ManageGUI.TITLE.getValue(),
                Placeholder.parsed("home_name", home.getName())
        )));

        this.player = player;
        this.home = home;

        this.initialize();
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        this.addPane(pane);
    }

    private GuiItem getDeleteButton() {
        return new GuiItem(
                PlayerConfig.Home.ManageGUI.DELETE_BUTTON.clone().build(),
                event -> {
                    event.setCancelled(true);
                    final HumanEntity clicker = event.getWhoClicked();


                }
        );
    }

    private GuiItem getRenameButton() {
        return new GuiItem(
                PlayerConfig.Home.ManageGUI.RENAME_BUTTON.clone().build(),
                event -> {
                    event.setCancelled(true);
                    final HumanEntity clicker = event.getWhoClicked();
                    // Logic for renaming the home
                }
        );
    }

    private GuiItem getPickIconButton() {
        return new GuiItem(
                PlayerConfig.Home.ManageGUI.PICK_ICON_BUTTON.clone().build(),
                event -> {
                    event.setCancelled(true);
                    final HumanEntity clicker = event.getWhoClicked();
                    // Logic for picking an icon for the home
                }
        );
    }

    private GuiItem getBackButton() {
        return new GuiItem(
                PlayerConfig.Home.ManageGUI.BACK_BUTTON.clone().build(),
                event -> {
                    event.setCancelled(true);
                    final HumanEntity clicker = event.getWhoClicked();
                    // Logic for going back to the previous menu
                }
        );
    }
}
