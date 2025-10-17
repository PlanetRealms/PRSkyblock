package gg.mylittleplanet.skyblock.player.home.gui;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.gui.GUIConfig;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.home.PlayerHome;
import gg.mylittleplanet.toolkit.callback.ChatCallback;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerHomeManageGUI extends ConfigChestGUI {
    private final StaticPane pane;

    private final MLPSounds sounds = INSTANCE.getSounds();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    private final @NotNull MLPPlayer player;
    private final @NotNull PlayerHome home;

    public PlayerHomeManageGUI(@NotNull MLPPlayer player, @NotNull PlayerHome home) {
        super("home_manage", Placeholder.parsed("home_name", home.getName()));

        this.player = player;
        this.home = home;
        this.pane = new StaticPane(0, 0, 9, this.getRows());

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
                                                MLPMessages.PLAYER_HOME_ALREADY_EXISTS.get(),
                                                Placeholder.parsed("home_name", str)
                                        ));
                                    }
                                    return !nameAlreadyUsed;
                                }
                        )
                        .onCancel(() -> {
                            sounds.get("player-home-rename-cancel").play(clicker);
                            clicker.sendMessage(ColorUtils.color(MLPMessages.PLAYER_HOME_RENAME_CANCEL.get()));
                        })
                        .onSuccess(str -> {
                            sounds.get("player-home-rename-success").play(clicker);
                            clicker.sendMessage(ColorUtils.color(
                                    MLPMessages.PLAYER_HOME_RENAME_SUCCESS.get(),
                                    Placeholder.parsed("new_name", str),
                                    Placeholder.parsed("old_name", home.getName())
                            ));
                            home.setName(str);
                            taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 ->
                                    new PlayerHomesGUI(player, clicker).show(clicker)
                            ));
                        })
                        .withPromptMessage(
                                ColorUtils.color(
                                        MLPMessages.PLAYER_HOME_RENAME_PROMPT.get(),
                                        Placeholder.parsed("home_name", home.getName())
                                )
                        )
                        .display();
            }));
        });

        final GUIConfig.GUIButton button = this.config.getItems().get("pick-icon");
        this.pane.addItem(new GuiItem(button.itemBuilder().clone()
                .setMaterial(this.home.getIconMaterial().name())
                .builder()
                .hideFlags()
                .build(), event -> {
            final HumanEntity clicker = event.getWhoClicked();

            this.taskScheduler.schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx -> new PlayerHomeIconPickerGUI(player, home).show(clicker)));
        }), Slot.fromIndex(button.slot()));

        this.setButton(this.pane, "back", new TagResolver[0], event -> {
            final HumanEntity clicker = event.getWhoClicked();
            this.taskScheduler.schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx -> new PlayerHomesGUI(player, clicker).show(clicker)));
        });

        this.addPane(pane);
    }
}
