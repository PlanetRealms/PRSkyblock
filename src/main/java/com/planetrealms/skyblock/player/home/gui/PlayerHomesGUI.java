package com.planetrealms.skyblock.player.home.gui;

import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.IF.pane.OutlinePane;
import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.home.PlayerHome;
import com.planetrealms.skyblock.player.home.config.PlayerHomeConfig;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlayerHomesGUI extends ConfigChestGUI {
    private final OutlinePane homesPane;
    private final OutlinePane unlockedPane;
    private final OutlinePane lockedPane;

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    private final @NotNull PRPlayer player;
    private final int unlockedSlots;

    public PlayerHomesGUI(@NotNull PRPlayer player, @NotNull HumanEntity bukkitPlayer) {
        super("player_homes");

        this.unlockedSlots = PermissionUtils.getAmount(bukkitPlayer, "pr.player.homes", 0);

        this.homesPane = new OutlinePane(9, this.getRows(), Pane.Priority.HIGH);
        this.unlockedPane = new OutlinePane(9, this.getRows(), Pane.Priority.NORMAL);
        this.lockedPane = new OutlinePane(9, this.getRows(), Pane.Priority.LOWEST);

        this.homesPane.applyMask(this.mask);
        this.unlockedPane.applyMask(this.mask);
        this.lockedPane.applyMask(this.mask);

        this.player = player;

        this.initialize();
    }

    @Override
    protected void fill() {
        player.getHomes().stream()
                .map(this::getHomeButton)
                .forEach(homesPane::addItem);

        // fill only unlocked slots
        final ConfigItemBuilder unlocked = this.items.get("unlocked").itemBuilder();
        if (unlocked.getMaterial() != null && !unlocked.getMaterial().equals("AIR"))
            for (int i = 0; i < unlockedSlots; i++) {
                unlockedPane.addItem(new GuiButton(
                        unlocked.clone()
                                .setTagResolvers(
                                        Placeholder.parsed("slot", String.valueOf(i + 1))
                                )
                                .builder()
                                .hideFlags()
                                .build(),
                        event -> event.setCancelled(true)
                ));
            }

        final ConfigItemBuilder locked = this.items.get("locked").itemBuilder();
        if (locked.getMaterial() != null && !locked.getMaterial().equals("AIR")) {
            for (int i = 0; i < PlayerHomeConfig.MAX_HOMES.get(); i++) {
                this.lockedPane.addItem(new GuiButton(
                        locked.clone()
                                .builder()
                                .hideFlags()
                                .build(),
                        event -> event.setCancelled(true)
                ));
            }
        }

        this.addPane(Slot.fromIndex(0), homesPane);
        this.addPane(Slot.fromIndex(0), unlockedPane);
        this.addPane(Slot.fromIndex(0), lockedPane);
    }

    private GuiButton getHomeButton(@NotNull PlayerHome home) {
        return new GuiButton(this.items.get("home").itemBuilder().clone()
                .setTagResolvers(
                        Placeholder.parsed("home_name", home.getName())
                )
                .builder()
                .material(home.getIcon())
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
