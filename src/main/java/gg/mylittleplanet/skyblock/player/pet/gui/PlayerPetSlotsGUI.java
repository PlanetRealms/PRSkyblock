package gg.mylittleplanet.skyblock.player.pet.gui;

import gg.mylittleplanet.toolkit.gui.button.GuiButton;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Mask;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.sound.MLPSound;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.PlayerPet;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetFactory;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.config.PetConfig;
import gg.mylittleplanet.skyblock.player.pet.config.PetImplTypeConfig;
import gg.mylittleplanet.skyblock.player.pet.item.PetItem;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.InvUtils;
import gg.mylittleplanet.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Map;
import java.util.stream.Stream;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerPetSlotsGUI extends ConfigChestGUI {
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

        this.petsPane = new StaticPane(9, this.getRows(), Pane.Priority.HIGH);
        this.unlockedPane = new OutlinePane(9, this.getRows(), Pane.Priority.NORMAL);
        this.lockedPane = new OutlinePane(9, this.getRows(), Pane.Priority.LOWEST);

        this.unlockedPane.applyMask(this.mask);
        this.lockedPane.applyMask(this.mask);

        this.player = player;

        this.initialize();
    }

    @Override
    protected void fill() {
        this.fillPetsPane();

        // fill only unlocked slots
        final ConfigItemBuilder unlocked = this.items.get("unlocked").itemBuilder();
        if (unlocked.getMaterial() != null && !unlocked.getMaterial().equals("AIR"))
            for (int i = 0; i < unlockedSlots; i++) {
                unlockedPane.addItem(new GuiButton(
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

        final ConfigItemBuilder locked = this.items.get("locked").itemBuilder();
        if (locked.getMaterial() != null && !locked.getMaterial().equals("AIR")) {
            for (int i = 0; i < PetConfig.MAX_PET_SLOTS.get(); i++) {
                this.lockedPane.addItem(new GuiButton(
                        locked.clone()
                                .builder()
                                .hideFlags()
                                .build(),
                        event -> event.setCancelled(true)
                ));
            }
        }

        this.addPane(Slot.fromIndex(0), petsPane);
        this.addPane(Slot.fromIndex(0), unlockedPane);
        this.addPane(Slot.fromIndex(0), lockedPane);

        this.setOnBottomClick(event -> {
            event.setCancelled(true);
            final HumanEntity clicker = event.getWhoClicked();
            final ItemStack itemStack = event.getCurrentItem();
            if (itemStack == null) return;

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
                clicker.sendMessage(ColorUtils.color(MLPMessages.PLAYER_PET_NO_EMPTY_SLOT.get()));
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
                    MLPMessages.PLAYER_PET_PUT_SLOT_SUCCESS.get(),
                    Placeholder.parsed("slot", String.valueOf(freeSlot + 1)),
                    Placeholder.component("pet_display", ColorUtils.color(playerPet.getDisplayName()))
            ));
            sounds.get("player-pet-put-slot-success").play(clicker);

            this.update();
        });
    }

    private void fillPetsPane() {
        final Mask mask = unlockedPane.getMask();

        player.getSlottedPets().entrySet().stream()
                .sorted(Comparator.comparingInt(Map.Entry::getKey))
                .map(entry -> {
                    final PlayerPet pet = entry.getValue();
                    final int index = entry.getKey();
                    final GuiButton guiItem = player.getSpawnedPet() != null &&
                            player.getSpawnedPet().getPlayerPet().equals(pet)
                            ? this.getPetSpawnedButton(player.getSpawnedPet(), index)
                            : this.getPetUnSpawnedButton(pet, index);
                    return Map.entry(index, guiItem);
                })
                .forEach(entry -> {
                    final int petSlotIndex = entry.getKey();
                    final GuiButton guiItem = entry.getValue();

                    // Use the new method to get actual slot from logical index
                    int actualSlotIndex = this.getActualSlotFromLogicalIndex(mask, petSlotIndex);

                    if (actualSlotIndex != -1) {
                        // Place pet in the correct enabled slot
                        this.petsPane.addItem(guiItem, Slot.fromIndex(actualSlotIndex));
                    } else {
                        // Fallback: if petSlotIndex is out of bounds, try to place at the last available slot
                        int lastAvailableSlot = getActualSlotFromLogicalIndex(mask, this.getEnabledSlotCount(mask) - 1);
                        if (lastAvailableSlot != -1) {
                            this.petsPane.addItem(guiItem, Slot.fromIndex(lastAvailableSlot));
                        }
                    }
                });
    }

    private GuiButton getPetUnSpawnedButton(@NotNull PlayerPet pet, int index) {
        final PetImplTypeConfig typeConfig = pet.getTypeConfig();
        final ItemStack petItem = pet.getItem();
        final ConfigItemBuilder itemBuilder = this.items.get("pet_unspawned").itemBuilder().clone();
        final GuiButton guiItem = new GuiButton(itemBuilder
                .setTypeFrom(petItem)
                .setTagResolvers(
                        Stream.concat(
                                Arrays.stream(PetItem.getSkinPlaceholders(pet)),
                                Stream.of(Placeholder.component("pet_display", ColorUtils.color(pet.getDisplayName())))
                        ).toArray(TagResolver[]::new)
                )
                .builder()
                .hideFlags()
                .prependLore(petItem.lore())
                .build()
        );

        guiItem.setAction(event -> {
            event.setCancelled(true);

            final HumanEntity clicker = event.getWhoClicked();

            if (event.isRightClick()) {
                this.removePetFromSlot(clicker, guiItem, pet, index);
            } else if (event.isLeftClick()) {
                taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                    clicker.closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                    // unspawn the currently spawned
                    final @Nullable PlayerPetInstance spawnedPet = player.getSpawnedPet();
                    if (spawnedPet != null)
                        this.killSpawnedPet(spawnedPet, clicker);

                    PlayerPetInstance.newInstance(player, pet, index, true);
                    clicker.sendMessage(ColorUtils.color(
                            MLPMessages.PLAYER_PET_SUMMON_SUCCESS.get(),
                            Placeholder.component("pet_display", ColorUtils.color(pet.getDisplayName()))
                    ));

                    if (typeConfig.summonSound() != null)
                        typeConfig.summonSound().play(clicker);
                }));
            }
        });

        return guiItem;
    }

    private GuiButton getPetSpawnedButton(@NotNull PlayerPetInstance petInstance, int index) {
        final PlayerPet pet = petInstance.getPlayerPet();
        final ItemStack petItem = pet.getItem();
        final GuiButton guiItem = new GuiButton(this.items.get("pet_spawned").itemBuilder().clone()
                .setTypeFrom(petItem)
                .setTagResolvers(
                        Placeholder.component("pet_display", ColorUtils.color(pet.getDisplayName()))
                )
                .builder()
                .addEnchantment(Enchantment.UNBREAKING, 1)
                .hideFlags()
                .prependLore(petItem.lore())
                .build()
        );

        guiItem.setAction(event -> {
            event.setCancelled(true);
            final HumanEntity clicker = event.getWhoClicked();

            if (event.isRightClick()) {
                this.killSpawnedPet(petInstance, clicker);
                this.removePetFromSlot(clicker, guiItem, pet, index);
            } else if (event.isLeftClick()) {
                this.killSpawnedPet(petInstance, clicker);

                this.petsPane.clear();
                this.fillPetsPane();
                this.update();

                this.sendDespawnMsgAndSound(clicker, petInstance);
            }
        });

        return guiItem;
    }

    private void removePetFromSlot(HumanEntity clicker, GuiButton guiItem, PlayerPet pet, int index) {
        final ItemStack item = pet.getItem();

        if (!InvUtils.canFit(clicker.getInventory(), item)) {
            clicker.sendMessage(ColorUtils.color(MLPMessages.PLAYER_PET_SLOT_REMOVE_FULL_INV.get()));
            sounds.get("player-pet-slot-remove-full-inv").play(clicker);
            return;
        }

        clicker.getInventory().addItem(item);
        petsPane.removeItem(guiItem);
        player.getSlottedPets().remove(index);

        clicker.sendMessage(ColorUtils.color(
                MLPMessages.PLAYER_PET_SLOT_REMOVE_SUCCESS.get(),
                Placeholder.component("pet_display", ColorUtils.color(pet.getDisplayName())),
                Placeholder.parsed("slot", String.valueOf(index + 1))
        ));
        sounds.get("player-pet-slot-remove-success").play(clicker);

        this.update();
    }

    private void killSpawnedPet(PlayerPetInstance spawnedPet, HumanEntity clicker) {
        spawnedPet.kill();
        player.setSpawnedPet(null);
        this.sendDespawnMsgAndSound(clicker, spawnedPet);
    }

    private void sendDespawnMsgAndSound(HumanEntity clicker, PlayerPetInstance spawnedPet) {
        clicker.sendMessage(ColorUtils.color(
                MLPMessages.PLAYER_PET_DESPAWN_SUCCESS.get(),
                Placeholder.component("pet_display", ColorUtils.color(spawnedPet.getPlayerPet().getDisplayName()))
        ));
        final MLPSound despawnSound = spawnedPet.getPlayerPet().getTypeConfig().despawnSound();
        if (despawnSound != null)
            despawnSound.play(clicker);

    }
}
