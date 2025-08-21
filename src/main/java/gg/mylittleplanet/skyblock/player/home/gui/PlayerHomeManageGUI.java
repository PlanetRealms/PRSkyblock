package gg.mylittleplanet.skyblock.player.home.gui;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.gui.CustomChestInventory;
import gg.mylittleplanet.skyblock.gui.InventoryConfig;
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
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerHomeManageGUI extends CustomChestInventory {
    private final StaticPane pane;

    private final MLPSounds sounds = INSTANCE.getSounds();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    private final @NotNull MLPPlayer player;
    private final @NotNull PlayerHome home;

    public PlayerHomeManageGUI(@NotNull MLPPlayer player, @NotNull PlayerHome home) {
        super("home_manage", Placeholder.parsed("home_name", home.getName()));

        this.player = player;
        this.home = home;
        this.pane = new StaticPane(0, 0, 9, ManageGUI.ROWS.getValue());
    }

    @Override
    protected void fill() {
        this.setItem("delete", event -> {
            final HumanEntity clicker = event.getWhoClicked();

            player.getHomes().remove(home);
            new PlayerHomesGUI(player, clicker).show(clicker);
        });

        this.setItem("rename", event -> {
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
        });

        final InventoryConfig.InventoryItem button = this.config.items().get("pick-icon");
        this.pane.addItem(new GuiItem(button.itemBuilder().clone()
                .setMaterial(this.home.getIconMaterial().name())
                .builder()
                .hideFlags()
                .build(), event -> {
            final HumanEntity clicker = event.getWhoClicked();

            this.taskScheduler.schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx -> new PlayerHomeIconPickerGUI(player, home).show(clicker)));
        }), Slot.fromIndex(button.slot()));

        this.setItem("back", event -> {
            final HumanEntity clicker = event.getWhoClicked();
            this.taskScheduler.schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx -> new PlayerHomesGUI(player, clicker).show(clicker)));
        });

        this.addPane(pane);
    }

    private void setItem(@NotNull String buttonName, @NotNull Consumer<@NotNull InventoryClickEvent> consumer) {
        final InventoryConfig.InventoryItem button = this.config.items().get(buttonName);
        this.pane.addItem(new GuiItem(button.itemBuilder().clone()
                .builder()
                .hideFlags()
                .build(), consumer), Slot.fromIndex(button.slot()));
    }
}
