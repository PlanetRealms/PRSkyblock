package gg.mylittleplanet.skyblock.player.home.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.config.PlayerConfig.Home.GUI;
import gg.mylittleplanet.skyblock.player.home.PlayerHome;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

public class PlayerHomesGUI extends ChestGui {
    private final OutlinePane homesPane;
    private final StaticPane fillerPane;

    private final @NotNull MLPPlayer player;

    public PlayerHomesGUI(@NotNull MLPPlayer player) {
        super(
                getRows(player.getHomes().size()),
                ComponentHolder.of(ColorUtils.color(
                        GUI.TITLE.getValue()
                ))
        );
        this.homesPane = new OutlinePane(0, 0, 9, getRows(player.getHomes().size()), Pane.Priority.HIGH);
        this.fillerPane = new StaticPane(0, 0, 9, getRows(player.getHomes().size()), Pane.Priority.LOW);

        this.player = player;

        this.initialize();
    }

    private static int getRows(int homeCount) {
        int calculatedRows = (int) Math.ceil(homeCount / 9f) + 1; // +1 for the navigation row
        return Math.max(2, Math.min(calculatedRows, 6)); // Cap at maximum of 6 rows
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        player.getHomes().stream()
                .map(this::getHomeButton)
                .forEach(homesPane::addItem);

        if (GUI.UNLOCKED_SLOT_BUTTON.getMaterial() != null && !GUI.UNLOCKED_SLOT_BUTTON.getMaterial().equals("AIR"))
            this.fillerPane.fillWith(GUI.UNLOCKED_SLOT_BUTTON.clone().build(), event -> event.setCancelled(true));

        if (GUI.LOCKED_SLOT_BUTTON.getMaterial() != null && !GUI.LOCKED_SLOT_BUTTON.getMaterial().equals("AIR"))
            this.fillerPane.fillWith(GUI.LOCKED_SLOT_BUTTON.clone().build(), event -> event.setCancelled(true));

        this.addPane(homesPane);
        this.addPane(fillerPane);
    }

    private GuiItem getHomeButton(@NotNull PlayerHome home) {
        return new GuiItem(GUI.HOME_BUTTON.clone()
                .setMaterial(home.getIconMaterial().name())
                .setTagResolvers(
                        Placeholder.parsed("home_name", home.getName())
                )
                .build(),
                event -> {
                    event.setCancelled(true);
                    final HumanEntity clicker = event.getWhoClicked();

                    if (event.isRightClick()) {
                        // FIXME open manage gui
                        new PlayerHomeManageGUI(player, home).show(clicker);
                        return;
                    }
                    clicker.closeInventory(InventoryCloseEvent.Reason.PLUGIN);
                    Bukkit.getServer().dispatchCommand(event.getWhoClicked(), "home " + home.getName());
                }
        );
    }
}
