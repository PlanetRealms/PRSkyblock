package gg.mylittleplanet.skyblock.player.pet.gui;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.PlayerPet;
import gg.mylittleplanet.skyblock.player.pet.skin.PetSkin;
import gg.mylittleplanet.skyblock.player.pet.skin.item.PetSkinItem;
import gg.mylittleplanet.skyblock.player.pet.skin.item.PetSkinItemPDC;
import gg.mylittleplanet.skyblock.player.pet.skin.PetSkinManager;
import gg.mylittleplanet.skyblock.player.pet.skin.slot.PetSkinSlot;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerPetManageGUI extends ConfigChestGUI {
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
            final int index = this.getActualSlotFromLogicalIndex(mask, i);

            final String skinId = this.pet.getSkins().get(slot);
            if (skinId == null) {
                this.pane.addItem(this.getSkinEmptyButton(slot), Slot.fromIndex(index));
                continue;
            }

            final PetSkin skin = this.petSkinManager.get(skinId);
            if (skin == null) {
                // skin doesn't exist, remove it from the pet
                this.pet.getSkins().remove(slot);
                final Player bukkitPlayer = player.getOnlinePlayer();
                bukkitPlayer.sendMessage(ColorUtils.color(
                        MLPMessages.PLAYER_PET_SKIN_INVALID_REMOVE_ITEM.get(),
                        Placeholder.component("skin", ColorUtils.color(skin.getDisplayName()))
                ));
                sounds.get("player-pet-skin-invalid-remove-setDisplayItem").play(bukkitPlayer);
                this.pane.addItem(this.getSkinEmptyButton(slot), Slot.fromIndex(index));
                continue;
            }

            this.pane.addItem(this.getSkinAppliedButton(slot, skin), Slot.fromIndex(index));
        }

        this.addPane(pane);

        this.setOnBottomClick(event -> {
            event.setCancelled(true);
            final HumanEntity clicker = event.getWhoClicked();
            final ItemStack itemStack = event.getCurrentItem();

            if (!PetSkinItemPDC.SKIN_ID.has(itemStack.getItemMeta())) return;
            final String skinId = PetSkinItemPDC.SKIN_ID.getString(itemStack.getItemMeta());
            final PetSkin skin = this.petSkinManager.get(skinId);
            if (skin == null) return;
            final String skinItemId = PetSkinItemPDC.SKIN_ITEM_ID.getString(itemStack.getItemMeta());
            final PetSkinItem skinItem = skin.skinItems().stream()
                    .filter(si -> si.id().equals(skinItemId))
                    .findFirst()
                    .orElse(null);
            if (skinItem == null) return;
            final PetSkinSlot petSlot = skinItem.slot();

            if (pet.getSkins().containsKey(petSlot)) {
                clicker.sendMessage(ColorUtils.color(
                        MLPMessages.PLAYER_PET_SKIN_SLOT_OCCUPIED.get(),
                        Placeholder.parsed("slot", petSlot.getDisplayName())
                ));
                sounds.get("player-pet-skin-slot-occupied").play(clicker);
                return;
            }

            final int itemIndex = this.getActualSlotFromLogicalIndex(mask, petSlot.getIndex());

            pet.getSkins().put(petSlot, skin.id());
            this.updateSpawnedPet(petSlot, skin.getSetDisplayItem(1));

            clicker.getInventory().removeItem(itemStack);

            pane.addItem(this.getSkinAppliedButton(petSlot, skin), Slot.fromIndex(itemIndex));
            this.update();

            clicker.sendMessage(ColorUtils.color(
                    MLPMessages.PLAYER_PET_SKIN_EQUIPPED.get(),
                    Placeholder.component("skin", ColorUtils.color(skin.getDisplayName())),
                    Placeholder.parsed("slot", petSlot.getDisplayName()),
                    Placeholder.component("pet_display", ColorUtils.color(pet.getDisplayName()))
            ));
            sounds.get("player-pet-skin-equipped").play(clicker);

            this.update();
        });
    }

    private GuiItem getSkinAppliedButton(@NotNull PetSkinSlot slot, @NotNull PetSkin skin) {
        return new GuiItem(
                skin.setDisplayItem().clone()
                        .builder()
                        .appendLore(ColorUtils.color(this.config.getItems().get("skin_applied").itemBuilder().getLore()))
                        .hideFlags()
                        .build(),
                event -> {
                    event.setCancelled(true);
                    final HumanEntity clicker = event.getWhoClicked();

                    // remove the setDisplayItem from the slot
                    final ItemStack itemStack = skin.getSetDisplayItem(1);
                    pet.getSkins().remove(slot);
                    this.updateSpawnedPet(slot, itemStack);

                    clicker.getInventory().addItem(itemStack);

                    pane.clear();
                    this.fill();
                    this.update();

                    clicker.sendMessage(ColorUtils.color(
                            MLPMessages.PLAYER_PET_SKIN_UNEQUIPPED.get(),
                            Placeholder.component("skin", ColorUtils.color(skin.getDisplayName())),
                            Placeholder.parsed("slot", slot.getDisplayName()),
                            Placeholder.component("pet_display", ColorUtils.color(pet.getDisplayName()))
                    ));
                    sounds.get("player-pet-skin-unequipped").play(clicker);
                }
        );
    }

    private GuiItem getSkinEmptyButton(@NotNull PetSkinSlot slot) {
        return new GuiItem(
                this.config.getItems().get("skin_empty").itemBuilder().build(),
                event -> event.setCancelled(true)
        );
    }

    private void updateSpawnedPet(@NotNull PetSkinSlot slot, @Nullable ItemStack itemStack) {
        if (player.getSpawnedPet() != null && player.getSpawnedPet().getPlayerPet().equals(pet))
            player.getSpawnedPet().setSkin(slot, itemStack);
    }
}
