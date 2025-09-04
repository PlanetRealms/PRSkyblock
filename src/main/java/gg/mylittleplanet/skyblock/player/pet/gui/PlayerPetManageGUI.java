package gg.mylittleplanet.skyblock.player.pet.gui;

import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.gui.ConfigChestInventory;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.home.config.PlayerHomeConfig.ManageGUI;
import gg.mylittleplanet.skyblock.player.pet.PlayerPet;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerPetManageGUI extends ConfigChestInventory {
    private final StaticPane pane;

    private final MLPSounds sounds = INSTANCE.getSounds();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    private final @NotNull MLPPlayer player;
    private final @NotNull PlayerPet pet;

    public PlayerPetManageGUI(@NotNull MLPPlayer player, @NotNull PlayerPet playerPet) {
        super(
                "player_pet_slot_manage",
                Placeholder.component("pet_display", ColorUtils.color(playerPet.getTypeConfig().display()))
        );

        this.player = player;
        this.pet = playerPet;
        this.pane = new StaticPane(0, 0, 9, ManageGUI.ROWS.getValue());
    }

    @Override
    protected void fill() {
        this.setButton(this.pane, "back", new TagResolver[0], event -> {
            final HumanEntity clicker = event.getWhoClicked();
            this.taskScheduler.schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx -> new PlayerPetSlotsGUI(player, clicker).show(clicker)));
        });

        this.addPane(pane);
    }
}
