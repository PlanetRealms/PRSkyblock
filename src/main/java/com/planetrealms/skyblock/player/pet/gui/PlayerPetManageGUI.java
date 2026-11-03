package com.planetrealms.skyblock.player.pet.gui;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.pet.PetUtils;
import com.planetrealms.skyblock.player.pet.PlayerPet;
import com.planetrealms.skyblock.player.pet.preview.PetPreviewConfig;
import com.planetrealms.skyblock.player.pet.preview.PetPreviewItem;
import com.planetrealms.skyblock.player.pet.skin.PetSkin;
import com.planetrealms.skyblock.player.pet.skin.PetSkinManager;
import com.planetrealms.skyblock.player.pet.skin.SelectedPetSkin;
import com.planetrealms.skyblock.player.pet.skin.item.PetSkinItem;
import com.planetrealms.skyblock.player.pet.skin.slot.PetSkinSlot;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.InvUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
public class PlayerPetManageGUI extends ConfigChestGUI {
    private final StaticPane equipmentPane;
    private final StaticPane previewPane;
    private final StaticPane controlsPane;
    private final List<Integer> equipmentSlots;

    private final PRSounds sounds = INSTANCE.getSounds();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PetSkinManager petSkinManager = INSTANCE.getPetSkinManager();

    private final PRPlayer player;
    private final PlayerPet playerPet;
    private final int petItemSlot;
    private int view;
    private int ticks;
    private boolean spinning = PetPreviewConfig.AUTO_ROTATE.get();

    public PlayerPetManageGUI(PRPlayer player, PlayerPet playerPet, int petItemSlot) {
        super("player_pet_manage");

        this.player = player;
        this.playerPet = playerPet;
        this.petItemSlot = petItemSlot;
        this.equipmentSlots = this.items.get("equipment_slots").slots().stream().sorted().toList();
        if (this.equipmentSlots.size() != PetSkinSlot.values().length)
            throw new IllegalStateException("Pet equipment GUI must define four equipment slots");

        this.equipmentPane = new StaticPane(9, this.getRows());
        this.previewPane = new StaticPane(9, this.getRows());
        this.controlsPane = new StaticPane(9, this.getRows());

        this.addResolver(Placeholder.component("pet_display", ColorUtils.color(playerPet.getDisplayName())));

        this.initialize();
        this.runPreviewTask();
    }

    @Override
    protected void fill() {
        this.drawEquipment();
        this.drawPreview();
        this.drawControls();

        this.addPane(Slot.fromIndex(0), this.equipmentPane);
        this.addPane(Slot.fromIndex(0), this.previewPane);
        this.addPane(Slot.fromIndex(0), this.controlsPane);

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
            if (this.playerPet.getSkins().containsKey(petSlot)) {
                clicker.sendMessage(ColorUtils.color(
                        PRMessages.PLAYER_PET_SKIN_SLOT_OCCUPIED.get(),
                        Placeholder.parsed("slot", petSlot.getDisplayName())
                ));
                this.sounds.get("player-pet-skin-slot-occupied").play(clicker);
                return;
            }

            this.playerPet.getSkins().put(petSlot, new SelectedPetSkin(skinId, skinItemId));
            clicker.getInventory().setItem(this.petItemSlot, this.playerPet.getItem());
            clicker.getInventory().removeItem(itemStack);

            this.drawEquipment();
            this.drawPreview();
            this.update();

            clicker.sendMessage(ColorUtils.color(
                    PRMessages.PLAYER_PET_SKIN_EQUIPPED.get(),
                    Placeholder.component("skin", ColorUtils.color(skinItem.getDisplayName())),
                    Placeholder.parsed("slot", petSlot.getDisplayName()),
                    Placeholder.component("pet_display", ColorUtils.color(this.playerPet.getDisplayName()))
            ));
            this.sounds.get("player-pet-skin-equipped").play(clicker);
        });
    }

    private void drawEquipment() {
        this.equipmentPane.clear();
        final PetSkinSlot[] slots = PetSkinSlot.values();
        for (int i = 0; i < slots.length; i++) {
            final PetSkinSlot slot = slots[i];
            final int index = this.equipmentSlots.get(i);
            final SelectedPetSkin selected = this.playerPet.getSkins().get(slot);
            if (selected == null) {
                this.equipmentPane.addItem(this.getSkinEmptyButton(slot), Slot.fromIndex(index));
                continue;
            }

            final PetSkin skin = this.petSkinManager.get(selected.skinId());
            if (skin == null) {
                this.handleInvalidSkinEquip(slot, index);
                continue;
            }

            final PetSkinItem skinItem = skin.getSkinItem(selected.skinItemId());
            if (skinItem == null) {
                this.handleInvalidSkinEquip(slot, index);
                continue;
            }

            this.equipmentPane.addItem(this.getSkinAppliedButton(slot, skin, skinItem), Slot.fromIndex(index));
        }
    }

    private void drawPreview() {
        this.previewPane.clear();

        final var previewItem = this.items.get("preview");
        final ItemStack item = PetPreviewItem.create(this.playerPet, this.view, previewItem.itemBuilder());
        if (item == null) {
            this.setButton(this.previewPane, "preview_unavailable", new TagResolver[0],
                    event -> event.setCancelled(true)
            );
            return;
        }

        for (int slot : previewItem.slots())
            this.previewPane.addItem(new GuiItem(item, event -> event.setCancelled(true)), Slot.fromIndex(slot));
    }

    private void drawControls() {
        this.controlsPane.clear();
        this.setButton(this.controlsPane, "rotate_left", new TagResolver[0], _ -> this.rotate(-1));
        this.setButton(this.controlsPane, "rotate_right", new TagResolver[0], _ -> this.rotate(1));
        this.setButton(this.controlsPane, this.spinning ? "spin_enabled" : "spin_disabled",
                new TagResolver[0], _ -> {
                    this.spinning = !this.spinning;
                    this.drawControls();
                    this.update();
                });
        
        
        // FIXME remove, make this a normal binding button and also finish the easter egg where the preview button shows you spin me round (Like a Record)
        //  and when clicked it opens this link https://youtu.be/PGNiXGX2nLU?si=S856Bd1-aGkHPAKy&t=60
        this.setButton(this.controlsPane, "back", new TagResolver[0], event ->
                new PlayerPetSlotsGUI(this.player, event.getWhoClicked()).show(event.getWhoClicked())
        );
    }

    private void rotate(int delta) {
        this.spinning = false;
        this.view = Math.floorMod(this.view + delta, PetPreviewConfig.getViewCount());
        this.ticks = 0;
        this.drawPreview();
        this.drawControls();
        this.update();
    }

    private void runPreviewTask() {
        this.taskScheduler.schedule(Tasks.timer(INSTANCE, 1L, 1L, ctx -> {
            if (this.getViewerCount() == 0) {
                ctx.cancel();
                return;
            }
            if (!this.spinning || ++this.ticks < PetPreviewConfig.getRotationInterval()) return;

            this.ticks = 0;
            this.view = (this.view + 1) % PetPreviewConfig.getViewCount();
            this.drawPreview();
            this.update();
        }));
    }

    private void handleInvalidSkinEquip(PetSkinSlot slot, int index) {
        PetUtils.handleInvalidSkin(slot, this.playerPet, this.player);
        this.equipmentPane.addItem(this.getSkinEmptyButton(slot), Slot.fromIndex(index));
    }

    private void handleInvalidSkinClick(HumanEntity clicker, ItemStack itemStack) {
        PetUtils.handleInvalidSkin(null, this.playerPet, this.player);
        this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ ->
                clicker.getInventory().remove(itemStack)
        ));
    }

    private GuiItem getSkinAppliedButton(PetSkinSlot slot, PetSkin skin, PetSkinItem skinItem) {
        return GuiButton.of(
                skinItem.displayItem().clone()
                        .builder()
                        .appendLore(ColorUtils.color(this.items.get("skin_applied").itemBuilder().getLore()))
                        .hideFlags(),
                event -> {
                    event.setCancelled(true);
                    final HumanEntity clicker = event.getWhoClicked();
                    final ItemStack itemStack = skinItem.getItemStack(skin, 1);

                    if (!InvUtils.canFit(clicker.getInventory(), itemStack)) {
                        clicker.sendMessage(ColorUtils.color(PRMessages.PLAYER_PET_SKIN_INVENTORY_FULL.get()));
                        this.sounds.get("player-pet-skin-inventory-full").play(clicker);
                        return;
                    }

                    this.playerPet.getSkins().remove(slot);
                    clicker.getInventory().setItem(this.petItemSlot, this.playerPet.getItem());
                    clicker.getInventory().addItem(itemStack);

                    this.drawEquipment();
                    this.drawPreview();
                    this.update();

                    clicker.sendMessage(ColorUtils.color(
                            PRMessages.PLAYER_PET_SKIN_UNEQUIPPED.get(),
                            Placeholder.component("skin", ColorUtils.color(skinItem.getDisplayName())),
                            Placeholder.parsed("slot", slot.getDisplayName()),
                            Placeholder.component("pet_display", ColorUtils.color(this.playerPet.getDisplayName()))
                    ));
                    this.sounds.get("player-pet-skin-unequipped").play(clicker);
                }
        );
    }

    private GuiItem getSkinEmptyButton(PetSkinSlot slot) {
        return GuiButton.of(
                this.items.get("skin_empty").itemBuilder().clone()
                        .setTagResolvers(Placeholder.parsed("slot", slot.getDisplayName()))
                        .builder(),
                event -> event.setCancelled(true)
        );
    }
}
