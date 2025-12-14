package gg.mylittleplanet.skyblock.player.pet.gui;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.PetUtils;
import gg.mylittleplanet.skyblock.player.pet.PlayerPet;
import gg.mylittleplanet.skyblock.player.pet.item.PetItem;
import gg.mylittleplanet.skyblock.player.pet.skin.PetSkin;
import gg.mylittleplanet.skyblock.player.pet.skin.PetSkinManager;
import gg.mylittleplanet.skyblock.player.pet.skin.SelectedPetSkin;
import gg.mylittleplanet.skyblock.player.pet.skin.item.PetSkinItem;
import gg.mylittleplanet.skyblock.player.pet.skin.slot.PetSkinSlot;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.InvUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerPetManageGUI extends ConfigChestGUI {
    private final StaticPane pane;

    private final MLPSounds sounds = INSTANCE.getSounds();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PetSkinManager petSkinManager = INSTANCE.getPetSkinManager();

    private final @NotNull MLPPlayer player;
    private final @NotNull PlayerPet playerPet;
    private final int petItemSlot;

    public PlayerPetManageGUI(@NotNull MLPPlayer player, @NotNull PlayerPet playerPet, int petItemSlot) {
        super("player_pet_manage");

        this.player = player;
        this.playerPet = playerPet;
        this.pane = new StaticPane(0, 0, 9, this.getRows());
        this.petItemSlot = petItemSlot;

        this.addResolver(Placeholder.component("pet_display", ColorUtils.color(playerPet.getDisplayName())));

        this.initialize();
    }

    @Override
    protected void fill() {
        final var equipped = playerPet.getSkins();
        final PetSkinSlot[] slots = PetSkinSlot.values();
        for (int i = 0; i < slots.length; i++) {
            final PetSkinSlot slot = slots[i];
            final int index = this.getActualSlotFromLogicalIndex(mask, i);

            final SelectedPetSkin selectedSkin = equipped.get(slot);
            if (selectedSkin == null) {
                this.pane.addItem(this.getSkinEmptyButton(slot), Slot.fromIndex(index));
                continue;
            }

            final PetSkin skin = this.petSkinManager.get(selectedSkin.skinId());
            if (skin == null) {
                this.handleInvalidSkinEquip(slot, index);
                continue;
            }

            final PetSkinItem skinItem = skin.getSkinItem(selectedSkin.skinItemId());
            if (skinItem == null) {
                this.handleInvalidSkinEquip(slot, index);
                continue;
            }

            this.pane.addItem(this.getSkinAppliedButton(slot, skin, skinItem), Slot.fromIndex(index));
        }

        this.addPane(pane);

        this.setOnBottomClick(event -> {
            event.setCancelled(true);
            final HumanEntity clicker = event.getWhoClicked();
            final ItemStack itemStack = event.getCurrentItem();
            if (itemStack == null) return;

            final ItemMeta itemMeta = itemStack.getItemMeta();
            if (!PetSkinItem.PDC.SKIN_ID.has(itemMeta)) return;

            final String skinId = PetSkinItem.PDC.SKIN_ID.getString(itemMeta);
            if (skinId == null) return;

            final PetSkin skin = this.petSkinManager.get(skinId);
            if (skin == null) {
                this.handleInvalidSkinClick(clicker, itemStack);
                return;
            }

            final String skinItemId = PetSkinItem.PDC.SKIN_ITEM_ID.getString(itemMeta);
            if (skinItemId == null) return;

            final PetSkinItem skinItem = skin.getSkinItem(skinItemId);
            if (skinItem == null) {
                this.handleInvalidSkinClick(clicker, itemStack);
                return;
            }

            final PetSkinSlot petSlot = skinItem.slot();

            if (playerPet.getSkins().containsKey(petSlot)) {
                clicker.sendMessage(ColorUtils.color(
                        MLPMessages.PLAYER_PET_SKIN_SLOT_OCCUPIED.get(),
                        Placeholder.parsed("slot", petSlot.getDisplayName())
                ));
                sounds.get("player-pet-skin-slot-occupied").play(clicker);
                return;
            }

            final int itemIndex = this.getActualSlotFromLogicalIndex(mask, petSlot.getIndex());

            playerPet.getSkins().put(petSlot, new SelectedPetSkin(skinId, skinItemId));
            // update the pet item with the new PDC data
            clicker.getInventory().setItem(petItemSlot, PetItem.getItem(playerPet));

            clicker.getInventory().removeItem(itemStack);

            pane.addItem(this.getSkinAppliedButton(petSlot, skin, skinItem), Slot.fromIndex(itemIndex));
            this.update();

            clicker.sendMessage(ColorUtils.color(
                    MLPMessages.PLAYER_PET_SKIN_EQUIPPED.get(),
                    Placeholder.component("skin", ColorUtils.color(skinItem.getDisplayName())),
                    Placeholder.parsed("slot", petSlot.getDisplayName()),
                    Placeholder.component("pet_display", ColorUtils.color(playerPet.getDisplayName()))
            ));
            sounds.get("player-pet-skin-equipped").play(clicker);

            this.update();
        });
    }

    private void handleInvalidSkinEquip(@NotNull PetSkinSlot slot, int index) {
        PetUtils.handleInvalidSkin(slot, playerPet, player);
        this.pane.addItem(this.getSkinEmptyButton(slot), Slot.fromIndex(index));
    }

    private void handleInvalidSkinClick(HumanEntity clicker, @NotNull ItemStack itemStack) {
        PetUtils.handleInvalidSkin(null, playerPet, player);
        taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                clicker.getInventory().remove(itemStack)
        ));
    }

    private GuiItem getSkinAppliedButton(@NotNull PetSkinSlot slot, @NotNull PetSkin skin, @NotNull PetSkinItem skinItem) {
        return new GuiItem(
                skinItem.displayItem().clone()
                        .builder()
                        .appendLore(ColorUtils.color(this.items.get("skin_applied").itemBuilder().getLore()))
                        .hideFlags()
                        .build(),
                event -> {
                    event.setCancelled(true);
                    final HumanEntity clicker = event.getWhoClicked();

                    final ItemStack itemStack = skinItem.getItemStack(skin, 1);

                    if (!InvUtils.canFit(clicker.getInventory(), itemStack)) {
                        clicker.sendMessage(ColorUtils.color(MLPMessages.PLAYER_PET_SKIN_INVENTORY_FULL.get()));
                        sounds.get("player-pet-skin-inventory-full").play(clicker);
                        return;
                    }

                    // remove the item from the slot
                    playerPet.getSkins().remove(slot);
                    // update the pet item with the new PDC data
                    clicker.getInventory().setItem(petItemSlot, PetItem.getItem(playerPet));
                    clicker.getInventory().addItem(itemStack);

                    pane.clear();
                    this.fill();
                    this.update();

                    clicker.sendMessage(ColorUtils.color(
                            MLPMessages.PLAYER_PET_SKIN_UNEQUIPPED.get(),
                            Placeholder.component("skin", ColorUtils.color(skinItem.getDisplayName())),
                            Placeholder.parsed("slot", slot.getDisplayName()),
                            Placeholder.component("pet_display", ColorUtils.color(playerPet.getDisplayName()))
                    ));
                    sounds.get("player-pet-skin-unequipped").play(clicker);
                }
        );
    }

    private GuiItem getSkinEmptyButton(@NotNull PetSkinSlot slot) {
        return new GuiItem(
                this.items.get("skin_empty").itemBuilder().build(),
                event -> event.setCancelled(true)
        );
    }
}
