package gg.mylittleplanet.skyblock.player.home.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.home.PlayerHome;
import gg.mylittleplanet.skyblock.player.home.config.PlayerHomeConfig.ManageGUI;
import gg.mylittleplanet.toolkit.chat.ChatCallback;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME make GUI configurable with pattern pane and filler items + actual buttons slots
public class PlayerHomeManageGUI extends ChestGui {
    private final StaticPane pane = new StaticPane(0, 0, 9, ManageGUI.ROWS.getValue());

    private final MLPSounds sounds = INSTANCE.getSounds();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    private final @NotNull MLPPlayer player;
    private final @NotNull PlayerHome home;

    public PlayerHomeManageGUI(@NotNull MLPPlayer player, @NotNull PlayerHome home) {
        super(
                ManageGUI.ROWS.getValue(),
                ComponentHolder.of(ColorUtils.color(
                        ManageGUI.TITLE.getValue(),
                        Placeholder.parsed("home_name", home.getName())
                ))
        );

        this.player = player;
        this.home = home;

        this.initialize();
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        pane.addItem(this.getDeleteButton(), Slot.fromIndex(ManageGUI.DELETE_BUTTON_SLOT.getValue()));
        pane.addItem(this.getRenameButton(), Slot.fromIndex(ManageGUI.RENAME_BUTTON_SLOT.getValue()));
        pane.addItem(this.getPickIconButton(), Slot.fromIndex(ManageGUI.PICK_ICON_BUTTON_SLOT.getValue()));
        pane.addItem(this.getBackButton(), Slot.fromIndex(ManageGUI.BACK_BUTTON_SLOT.getValue()));

        this.addPane(pane);
    }

    private GuiItem getDeleteButton() {
        return new GuiItem(
                ManageGUI.DELETE_BUTTON.clone()
                        .builder()
                        .hideFlags()
                        .build(),
                event -> {
                    event.setCancelled(true);
                    final HumanEntity clicker = event.getWhoClicked();

                    player.getHomes().remove(home);
                    new PlayerHomesGUI(player, clicker).show(clicker);
                }
        );
    }

    private GuiItem getRenameButton() {
        return new GuiItem(
                ManageGUI.RENAME_BUTTON.clone()
                        .builder()
                        .hideFlags()
                        .build(),
                event -> {
                    event.setCancelled(true);
                    final Player clicker = (Player) event.getWhoClicked();

                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        clicker.closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                        clicker.sendMessage(ColorUtils.color(
                                MLPMessages.PLAYER_HOME_RENAME_PROMPT.getValue(),
                                Placeholder.parsed("home_name", home.getName())
                        ));
                        sounds.get("player-home-rename-prompt").play(clicker);
                        new ChatCallback<>(clicker, ChatCallback.Parser.STRING)
                                .onCondition(str -> {
                                            boolean nameAlreadyUsed = player.getHomes().stream()
                                                    .anyMatch(home -> home.getName().equals(str));
                                            if (nameAlreadyUsed) {
                                                sounds.get("player-home-already-exists").play(clicker);
                                                clicker.sendMessage(ColorUtils.color(
                                                        MLPMessages.PLAYER_HOME_ALREADY_EXISTS.getValue(),
                                                        Placeholder.parsed("home_name", str)
                                                ));
                                            }
                                            return !nameAlreadyUsed;
                                        }
                                )
                                .onCancel(ignored -> {
                                    sounds.get("player-home-rename-cancel").play(clicker);
                                    clicker.sendMessage(ColorUtils.color(MLPMessages.PLAYER_HOME_RENAME_CANCEL.getValue()));
                                })
                                .onSuccess(str -> {
                                    sounds.get("player-home-rename-success").play(clicker);
                                    clicker.sendMessage(ColorUtils.color(
                                            MLPMessages.PLAYER_HOME_RENAME_SUCCESS.getValue(),
                                            Placeholder.parsed("new_name", str),
                                            Placeholder.parsed("old_name", home.getName())
                                    ));
                                    home.setName(str);
                                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 ->
                                            new PlayerHomesGUI(player, clicker).show(clicker)
                                    ));
                                });
                    }));
                }
        );
    }

    private GuiItem getPickIconButton() {
        return new GuiItem(
                ManageGUI.PICK_ICON_BUTTON.clone()
                        .setMaterial(home.getIconMaterial().name())
                        .builder()
                        .hideFlags()
                        .build(),
                event -> {
                    event.setCancelled(true);
                    final HumanEntity clicker = event.getWhoClicked();

                    new PlayerHomeIconPickerGUI(player, home).show(clicker);
                }
        );
    }

    private GuiItem getBackButton() {
        return new GuiItem(
                ManageGUI.BACK_BUTTON.clone()
                        .builder()
                        .hideFlags()
                        .build(),
                event -> {
                    event.setCancelled(true);
                    final HumanEntity clicker = event.getWhoClicked();
                    new PlayerHomesGUI(player, clicker).show(clicker);
                }
        );
    }
}
