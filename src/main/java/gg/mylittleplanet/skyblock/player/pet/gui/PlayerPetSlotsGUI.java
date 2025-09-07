package gg.mylittleplanet.skyblock.player.pet.gui;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Mask;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.gui.ConfigChestInventory;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.PlayerPet;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetFactory;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.config.PetConfig;
import gg.mylittleplanet.skyblock.player.pet.config.PetImplTypeConfig;
import gg.mylittleplanet.skyblock.player.pet.item.PetItem;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.config.sound.ConfigSound;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import gg.mylittleplanet.toolkit.utils.InvUtils;
import gg.mylittleplanet.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerPetSlotsGUI extends ConfigChestInventory {
    private final StaticPane petsPane;
    private final OutlinePane unlockedPane;
    private final OutlinePane lockedPane;

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final MLPSounds sounds = INSTANCE.getSounds();

    private final @NotNull MLPPlayer player;
    private final int unlockedSlots;

    public PlayerPetSlotsGUI(@NotNull MLPPlayer player, @NotNull HumanEntity bukkitPlayer) {
        super("player_pet_slots");

        this.unlockedSlots = PermissionUtils.getAmount(bukkitPlayer, "mlp.player.pet.slots", 0);

        this.petsPane = new StaticPane(0, 0, 9, this.getRows(), Pane.Priority.HIGH);
        this.unlockedPane = new OutlinePane(0, 0, 9, this.getRows(), Pane.Priority.NORMAL);
        this.lockedPane = new OutlinePane(0, 0, 9, this.getRows(), Pane.Priority.LOWEST);

        this.unlockedPane.applyMask(this.mask);
        this.lockedPane.applyMask(this.mask);

        this.player = player;

        this.initialize();
    }

    @Override
    protected void fill() {
        this.fillPetsPane();

        // fill only unlocked slots
        final ConfigItemBuilder unlocked = this.config.items().get("unlocked").itemBuilder();
        if (unlocked.getMaterial() != null && !unlocked.getMaterial().equals("AIR"))
            for (int i = 0; i < unlockedSlots; i++) {
                unlockedPane.addItem(new GuiItem(
                        unlocked.clone()
                                .setTagResolvers(
                                        Placeholder.parsed("slot", String.valueOf(i + 1))
                                )
                                .builder()
                                .hideFlags()
                                .build(),
                        event -> event.setCancelled(true)
                ));
            }

        final ConfigItemBuilder locked = this.config.items().get("locked").itemBuilder();
        if (locked.getMaterial() != null && !locked.getMaterial().equals("AIR")) {
            for (int i = 0; i < PetConfig.MAX_PET_SLOTS.getValue(); i++) {
                this.lockedPane.addItem(new GuiItem(
                        locked.clone()
                                .builder()
                                .hideFlags()
                                .build(),
                        event -> event.setCancelled(true)
                ));
            }
        }

        this.addPane(petsPane);
        this.addPane(unlockedPane);
        this.addPane(lockedPane);

        this.setOnBottomClick(event -> {
            event.setCancelled(true);
            final HumanEntity clicker = event.getWhoClicked();
            final ItemStack itemStack = event.getCurrentItem();

            if (!PetItem.PDC.ID.has(itemStack.getItemMeta())) return;


            // Find the first free slot index
            int freeSlot = -1;
            for (int i = 0; i < unlockedSlots; i++) {
                if (!player.getSlottedPets().containsKey(i)) {
                    freeSlot = i;
                    break;
                }
            }

            if (freeSlot < 0) {
                clicker.sendMessage(ColorUtils.color(MLPMessages.PLAYER_PET_NO_EMPTY_SLOT.getValue()));
                sounds.get("player-pet-no-empty-slot").play(clicker);
                return;
            }

            final PlayerPet playerPet = PlayerPetFactory.fromItem(itemStack);
            if (playerPet == null) return;

            clicker.getInventory().removeItem(itemStack);

            player.getSlottedPets().put(freeSlot, playerPet);

            petsPane.clear();
            this.fillPetsPane();

            clicker.sendMessage(ColorUtils.color(
                    MLPMessages.PLAYER_PET_PUT_SLOT_SUCCESS.getValue(),
                    Placeholder.parsed("slot", String.valueOf(freeSlot + 1)),
                    Placeholder.component("pet_display", ColorUtils.color(playerPet.getDisplayName()))
            ));
            sounds.get("player-pet-put-slot-success").play(clicker);

            this.update();
        });
    }

    private void fillPetsPane() {
        final Mask mask = unlockedPane.getMask();

        // Get all enabled positions in order
        final List<Integer> enabledSlots = new ArrayList<>();
        for (int y = 0; y < mask.getHeight(); y++)
            for (int x = 0; x < mask.getLength(); x++)
                if (mask.isEnabled(x, y))
                    enabledSlots.add(y * mask.getLength() + x);

        player.getSlottedPets().entrySet().stream()
                .sorted(Comparator.comparingInt(Map.Entry::getKey))
                .map(entry -> {
                    final PlayerPet pet = entry.getValue();
                    final int index = entry.getKey();
                    final GuiItem guiItem = player.getSpawnedPet() != null &&
                            player.getSpawnedPet().getPlayerPet().equals(pet)
                            ? this.getPetSpawnedButton(player.getSpawnedPet(), index)
                            : this.getPetUnSpawnedButton(pet, index);
                    return Map.entry(index, guiItem);
                })
                .forEach(entry -> {
                    final int petSlotIndex = entry.getKey();
                    final GuiItem guiItem = entry.getValue();

                    // Check if we have enough enabled slots for this pet's index
                    if (petSlotIndex < enabledSlots.size()) {
                        // Place pet in the Nth enabled slot
                        int actualSlotIndex = enabledSlots.get(petSlotIndex);
                        this.petsPane.addItem(guiItem, Slot.fromIndex(actualSlotIndex));
                    } else {
                        // Fallback: place at the end if we somehow have more pets than enabled slots
                        if (!enabledSlots.isEmpty()) {
                            final int lastEnabledSlot = enabledSlots.getLast();
                            this.petsPane.addItem(guiItem, Slot.fromIndex(lastEnabledSlot));
                        }
                    }
                });
    }

    private GuiItem getPetUnSpawnedButton(@NotNull PlayerPet pet, int index) {
        final PetImplTypeConfig typeConfig = pet.getTypeConfig();
        final ConfigItemBuilder typeBuilder = typeConfig.item();
        final GuiItem guiItem = new GuiItem(this.config.items().get("pet_unspawned").itemBuilder().clone()
                .setMaterial(typeBuilder.getMaterial())
                .setCustomModel(typeBuilder.getCustomModel())
                .setTagResolvers(
                        Placeholder.component("pet_display", ColorUtils.color(pet.getDisplayName()))
                )
                .builder()
                .hideFlags()
                .build()
        );

        guiItem.setAction(event -> {
            event.setCancelled(true);

            final HumanEntity clicker = event.getWhoClicked();

            if (event.isShiftClick()) {
                this.removePetFromSlot(clicker, guiItem, pet, index);
            } else if (event.isRightClick()) {
                taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                        new PlayerPetManageGUI(player, pet).show(clicker)
                ));
            } else if (event.isLeftClick()) {
                taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                    clicker.closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                    // unspawn the currently spawned
                    final @Nullable PlayerPetInstance spawnedPet = player.getSpawnedPet();
                    if (spawnedPet != null)
                        this.killSpawnedPet(spawnedPet, clicker);

                    PlayerPetInstance.newInstance(player, pet);
                    clicker.sendMessage(ColorUtils.color(
                            MLPMessages.PLAYER_PET_SUMMON_SUCCESS.getValue(),
                            Placeholder.component("pet_display", ColorUtils.color(pet.getDisplayName()))
                    ));

                    if (typeConfig.summonSound() != null)
                        typeConfig.summonSound().play(clicker);
                }));
            }
        });

        return guiItem;
    }

    private GuiItem getPetSpawnedButton(@NotNull PlayerPetInstance petInstance, int index) {
        final PlayerPet pet = petInstance.getPlayerPet();
        final PetImplTypeConfig typeConfig = pet.getTypeConfig();
        final ConfigItemBuilder typeBuilder = typeConfig.item();
        final GuiItem guiItem = new GuiItem(this.config.items().get("pet_spawned").itemBuilder().clone()
                .setMaterial(typeBuilder.getMaterial())
                .setCustomModel(typeBuilder.getCustomModel())
                .setTagResolvers(
                        Placeholder.component("pet_display", ColorUtils.color(pet.getDisplayName()))
                )
                .builder()
                .addEnchantment(Enchantment.UNBREAKING, 1)
                .hideFlags()
                .build()
        );

        guiItem.setAction(event -> {
            event.setCancelled(true);
            final HumanEntity clicker = event.getWhoClicked();

            if (event.isShiftClick()) {
                this.killSpawnedPet(petInstance, clicker);
                this.removePetFromSlot(clicker, guiItem, pet, index);
            } else if (event.isRightClick()) {
                taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                        new PlayerPetManageGUI(player, pet).show(clicker)
                ));
                sounds.get("pet-manage-gui-open").play(clicker);
            } else if (event.isLeftClick()) {
                this.killSpawnedPet(petInstance, clicker);

                this.petsPane.clear();
                this.fillPetsPane();
                this.update();

                clicker.sendMessage(ColorUtils.color(MLPMessages.PLAYER_PET_DESPAWN_SUCCESS.getValue()));
            }
        });

        return guiItem;
    }

    private void removePetFromSlot(HumanEntity clicker, GuiItem guiItem, PlayerPet pet, int index) {
        final ItemStack item = PetItem.getItem(pet.getTypeConfig());

        if (!InvUtils.canFit(clicker.getInventory(), item)) {
            clicker.sendMessage(ColorUtils.color(MLPMessages.PLAYER_PET_SLOT_REMOVE_FULL_INV.getValue()));
            sounds.get("player-pet-slot-remove-full-inv").play(clicker);
            return;
        }

        clicker.getInventory().addItem(item);
        petsPane.removeItem(guiItem);
        player.getSlottedPets().remove(index);

        clicker.sendMessage(ColorUtils.color(
                MLPMessages.PLAYER_PET_SLOT_REMOVE_SUCCESS.getValue(),
                Placeholder.component("pet_display", ColorUtils.color(pet.getDisplayName())),
                Placeholder.parsed("slot", String.valueOf(index + 1))
        ));
        sounds.get("player-pet-slot-remove-success").play(clicker);

        this.update();
    }

    private void killSpawnedPet(PlayerPetInstance spawnedPet, HumanEntity clicker) {
        spawnedPet.kill();
        player.setSpawnedPet(null);
        final ConfigSound despawnSound = spawnedPet.getPlayerPet().getTypeConfig().despawnSound();
        if (despawnSound != null)
            despawnSound.play(clicker);
    }
}
