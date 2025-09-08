package gg.mylittleplanet.skyblock.player.pet.gui;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.gui.ConfigChestInventory;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.PlayerPet;
import gg.mylittleplanet.skyblock.player.pet.skin.PetSkin;
import gg.mylittleplanet.skyblock.player.pet.skin.PetSkinManager;
import gg.mylittleplanet.skyblock.player.pet.skin.PetSkinSlot;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME needs to be finished
public class PlayerPetManageGUI extends ConfigChestInventory {
    private final StaticPane pane;

    private final MLPSounds sounds = INSTANCE.getSounds();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PetSkinManager petSkinManager = INSTANCE.getPetSkinManager();

    private final @NotNull MLPPlayer player;
    private final @NotNull PlayerPet pet;

    public PlayerPetManageGUI(@NotNull MLPPlayer player, @NotNull PlayerPet playerPet) {
        super(
                "player_pet_manage",
                Placeholder.component("pet_display", ColorUtils.color(playerPet.getDisplayName()))
        );

        this.player = player;
        this.pet = playerPet;
        this.pane = new StaticPane(0, 0, 9, this.getRows());

        this.initialize();
    }

    @Override
    protected void fill() {
        this.setButton(this.pane, "back", new TagResolver[0], event -> {
            final HumanEntity clicker = event.getWhoClicked();
            this.taskScheduler.schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx -> new PlayerPetSlotsGUI(player, clicker).show(clicker)));
        });

        final PetSkinSlot[] slots = PetSkinSlot.values();
        for (int i = 0; i < slots.length; i++) {
            final PetSkinSlot slot = slots[i];

            final String skinId = this.pet.getSkins().get(slot);
            if (skinId == null) continue;

            final PetSkin skin = this.petSkinManager.get(skinId);
            if (skin == null) continue;

            final int index = this.getActualSlotFromLogicalIndex(mask, i);
            this.pane.addItem(this.getSkinButton(slot, skin), Slot.fromIndex(index));
        }

        this.addPane(pane);
    }

    private GuiItem getSkinButton(@NotNull PetSkinSlot slot, @NotNull PetSkin skin) {
        return new GuiItem(skin.item().clone()
                .builder()
                .appendLore(ColorUtils.color(this.config.items().get("skin").itemBuilder().getLore()))
                .hideFlags()
                .build(),
                event -> {
                    event.setCancelled(true);
                    final HumanEntity clicker = event.getWhoClicked();

                    // FIXME finish action
                }
        );
    }
}
