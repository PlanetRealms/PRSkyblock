package com.planetrealms.skyblock.player.home.gui;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.IF.pane.OutlinePane;
import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.home.PlayerHome;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlayerHomesGUI extends ConfigChestGUI {
    private final OutlinePane homesPane;
    private final OutlinePane unlockedPane;

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    private final @NotNull PRPlayer player;
    private final int unlockedSlots;

    public PlayerHomesGUI(@NotNull PRPlayer player, @NotNull HumanEntity bukkitPlayer) {
        super("player_homes");

        this.unlockedSlots = Math.min(PermissionUtils.getAmount(bukkitPlayer, "pr.player.homes", 0), getHomeSlotCount());

        this.homesPane = new OutlinePane(9, this.getRows(), Pane.Priority.HIGH);
        this.unlockedPane = new OutlinePane(9, this.getRows(), Pane.Priority.NORMAL);

        this.homesPane.applyMask(this.mask);
        this.unlockedPane.applyMask(this.mask);

        this.player = player;

        this.initialize();
    }

    public static int getHomeSlotCount() {
        return (int) Arrays.stream(INSTANCE.getGUIConfigManager().getOrThrow("player_homes").getPattern())
                .flatMapToInt(String::chars)
                .filter(character -> character == '0')
                .count();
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
                unlockedPane.addItem(GuiButton.of(
                        unlocked.clone()
                                .setTagResolvers(
                                        Placeholder.parsed("slot", String.valueOf(i + 1))
                                )
                                .builder()
                                .hideFlags(),
                        event -> event.setCancelled(true)
                ));
            }

        this.addPane(Slot.fromIndex(0), homesPane);
        this.addPane(Slot.fromIndex(0), unlockedPane);
    }

    private GuiItem getHomeButton(@NotNull PlayerHome home) {
        return GuiButton.of(this.items.get("home").itemBuilder().clone()
                .setTagResolvers(
                        Placeholder.parsed("home_name", home.getName())
                )
                .builder()
                .material(home.getIcon())
                .hideFlags(),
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
