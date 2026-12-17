package com.planetrealms.skyblock.player.home.gui;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.home.PlayerHome;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlayerHomesGUI extends ConfigChestGUI {
    private final StaticPane homesPane;
    private final List<Integer> homeSlots;

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    private final @NotNull PRPlayer player;
    private final int unlockedSlots;

    public PlayerHomesGUI(@NotNull PRPlayer player, @NotNull HumanEntity bukkitPlayer) {
        super("player_homes");

        this.homeSlots = this.items.get("locked").slots().stream().sorted().toList();
        this.unlockedSlots = Math.min(
                PermissionUtils.getMaxAmount(bukkitPlayer, "pr.player.homes", 0),
                this.homeSlots.size()
        );
        this.homesPane = new StaticPane(9, this.getRows(), Pane.Priority.HIGH);
        this.player = player;

        this.initialize();
    }

    public static int getHomeSlotCount() {
        return INSTANCE.getGUIConfigManager().getOrThrow("player_homes").getItems().get("locked").slots().size();
    }

    @Override
    protected void fill() {
        this.homesPane.clear();

        final ConfigItemBuilder locked = this.items.get("locked").itemBuilder();
        if (locked.getMaterial() != null && !locked.getMaterial().equals("AIR"))
            this.setButton(this.homesPane, "locked", new TagResolver[0], event -> event.setCancelled(true));

        final ConfigItemBuilder unlocked = this.items.get("unlocked").itemBuilder();
        if (unlocked.getMaterial() != null && !unlocked.getMaterial().equals("AIR")) {
            for (int i = 0; i < this.unlockedSlots; i++) {
                this.homesPane.addItem(GuiButton.of(
                        unlocked.clone()
                                .setTagResolvers(Placeholder.parsed("slot", String.valueOf(i + 1)))
                                .builder()
                                .hideFlags(),
                        event -> event.setCancelled(true)
                ), Slot.fromIndex(this.homeSlots.get(i)));
            }
        }

        int index = 0;
        for (PlayerHome home : this.player.getHomes()) {
            if (index >= this.homeSlots.size()) break;
            this.homesPane.addItem(this.getHomeButton(home), Slot.fromIndex(this.homeSlots.get(index++)));
        }

        this.addPane(Slot.fromIndex(0), this.homesPane);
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
