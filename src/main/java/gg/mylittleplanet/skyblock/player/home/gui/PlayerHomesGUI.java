package gg.mylittleplanet.skyblock.player.home.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.home.PlayerHome;
import gg.mylittleplanet.skyblock.player.home.config.PlayerHomeConfig.GUI;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import gg.mylittleplanet.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME make GUI configurable with pattern pane and filler items + actual buttons slots
public class PlayerHomesGUI extends ChestGui {
    private final OutlinePane homesPane;
    private final OutlinePane unlockedPane;
    private final StaticPane lockedPane;

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    private final @NotNull MLPPlayer player;
    private final int unlockedSlots;

    public PlayerHomesGUI(@NotNull MLPPlayer player, @NotNull HumanEntity bukkitPlayer) {
        super(
                getRows(player.getHomes().size()),
                ComponentHolder.of(ColorUtils.color(
                        GUI.TITLE.getValue()
                ))
        );

        this.unlockedSlots = PermissionUtils.getAmount(bukkitPlayer, "mlp.player.homes", 0);

        this.homesPane = new OutlinePane(0, 0, 9, getRows(player.getHomes().size()), Pane.Priority.HIGH);
        this.unlockedPane = new OutlinePane(0, 0, 9, getRows(player.getHomes().size()), Pane.Priority.NORMAL);
        this.lockedPane = new StaticPane(0, 0, 9, getRows(player.getHomes().size()), Pane.Priority.LOW);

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

        // fill only unlocked slots
        if (GUI.UNLOCKED_SLOT_BUTTON.getMaterial() != null && !GUI.UNLOCKED_SLOT_BUTTON.getMaterial().equals("AIR"))
            for (int i = 0; i < unlockedSlots; i++) {
                unlockedPane.addItem(new GuiItem(
                        GUI.UNLOCKED_SLOT_BUTTON.clone()
                                .setTagResolvers(
                                        Placeholder.parsed("slot", String.valueOf(i + 1))
                                )
                                .builder()
                                .hideFlags()
                                .build(),
                        event -> event.setCancelled(true)
                ));
            }

        if (GUI.LOCKED_SLOT_BUTTON.getMaterial() != null && !GUI.LOCKED_SLOT_BUTTON.getMaterial().equals("AIR"))
            this.lockedPane.fillWith(GUI.LOCKED_SLOT_BUTTON.clone()
                    .builder()
                    .hideFlags()
                    .build(),
                    event -> event.setCancelled(true)
            );

        this.addPane(homesPane);
        this.addPane(unlockedPane);
        this.addPane(lockedPane);
    }

    private GuiItem getHomeButton(@NotNull PlayerHome home) {
        return new GuiItem(GUI.HOME_BUTTON.clone()
                .setMaterial(home.getIconMaterial().name())
                .setTagResolvers(
                        Placeholder.parsed("home_name", home.getName())
                )
                .builder()
                .hideFlags()
                .build(),
                event -> {
                    event.setCancelled(true);
                    final HumanEntity clicker = event.getWhoClicked();

                    if (event.isRightClick()) {
                        new PlayerHomeManageGUI(player, home).show(clicker);
                        return;
                    }

                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        clicker.closeInventory(InventoryCloseEvent.Reason.PLUGIN);
                        Bukkit.getServer().dispatchCommand(event.getWhoClicked(), "home " + home.getName());
                    }));
                }
        );
    }
}
