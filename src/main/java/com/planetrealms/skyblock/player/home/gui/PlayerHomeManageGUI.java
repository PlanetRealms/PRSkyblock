package com.planetrealms.skyblock.player.home.gui;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.gui.GUIConfig;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.home.PlayerHome;
import com.planetrealms.toolkit.callback.ChatCallback;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlayerHomeManageGUI extends ConfigChestGUI {
    private final StaticPane pane;

    private final PRSounds sounds = INSTANCE.getSounds();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    private final @NotNull PRPlayer player;
    private final @NotNull PlayerHome home;

    public PlayerHomeManageGUI(@NotNull PRPlayer player, @NotNull PlayerHome home) {
        super("home_manage");

        this.player = player;
        this.home = home;
        this.pane = new StaticPane(9, this.getRows());

        this.addResolver(Placeholder.parsed("home_name", home.getName()));

        this.initialize();
    }

    @Override
    protected void fill() {
        this.setButton(this.pane, "delete", new TagResolver[0], event -> {
            final HumanEntity clicker = event.getWhoClicked();

            player.getHomes().remove(home);
            taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                    new PlayerHomesGUI(player, clicker).show(clicker)
            ));
        });

        this.setButton(this.pane, "rename", new TagResolver[0], event -> {
            final Player clicker = (Player) event.getWhoClicked();

            clicker.sendMessage(ColorUtils.color(
                    PRMessages.PLAYER_HOME_RENAME_PROMPT.get(),
                    Placeholder.parsed("home_name", home.getName())
            ));
            taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                clicker.closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                sounds.get("player-home-rename-prompt").play(clicker);
                new ChatCallback<>(ChatCallback.Parser.STRING, clicker)
                        .onCondition(str -> {
                                    boolean nameAlreadyUsed = player.getHomes().stream()
                                            .anyMatch(home -> home.getName().equals(str));
                                    if (nameAlreadyUsed) {
                                        sounds.get("player-home-already-exists").play(clicker);
                                        clicker.sendMessage(ColorUtils.color(
                                                PRMessages.PLAYER_HOME_ALREADY_EXISTS.get(),
                                                Placeholder.parsed("home_name", str)
                                        ));
                                    }
                                    return !nameAlreadyUsed;
                                }
                        )
                        .onCancel(() -> {
                            sounds.get("player-home-rename-cancel").play(clicker);
                            clicker.sendMessage(ColorUtils.color(PRMessages.PLAYER_HOME_RENAME_CANCEL.get()));
                        })
                        .onSuccess(str -> {
                            sounds.get("player-home-rename-success").play(clicker);
                            clicker.sendMessage(ColorUtils.color(
                                    PRMessages.PLAYER_HOME_RENAME_SUCCESS.get(),
                                    Placeholder.parsed("new_name", str),
                                    Placeholder.parsed("old_name", home.getName())
                            ));
                            home.setName(str);
                            taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 ->
                                    new PlayerHomesGUI(player, clicker).show(clicker)
                            ));
                        })
                        .display();
            }));
        });

        final GUIConfig.GUIButton button = this.items.get("pick-icon");
        final GuiItem guiItem = GuiButton.of(button.itemBuilder().clone()
                .builder()
                .material(this.home.getIcon())
                .hideFlags(), event -> {
            final HumanEntity clicker = event.getWhoClicked();

            this.taskScheduler.schedule(Tasks.sync(PRSkyblock.INSTANCE, ctx -> new PlayerHomeIconPickerGUI(player, home).show(clicker)));
        });

        for (int slot : button.slots())
            this.pane.addItem(guiItem, Slot.fromIndex(slot));

        this.setButton(this.pane, "back", new TagResolver[0], event -> {
            event.setCancelled(true);
            final HumanEntity clicker = event.getWhoClicked();
            this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                    new PlayerHomesGUI(this.player, clicker).show(clicker)
            ));
        });

        this.addPane(Slot.fromIndex(0), pane);
    }
}
