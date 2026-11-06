package com.planetrealms.skyblock.player.pet.egg.gui;

import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.lost_items.PlayerItemDelivery;
import com.planetrealms.skyblock.player.pet.PlayerPetFactory;
import com.planetrealms.skyblock.player.pet.config.PetImplTypeConfig;
import com.planetrealms.skyblock.player.pet.egg.PetEggInstance;
import com.planetrealms.skyblock.player.pet.egg.task.PetEggHatchedPickupTask;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.InvUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PetEggGUI extends ConfigChestGUI {
    private final StaticPane takePane;
    private final StaticPane cancelPane;
    @Getter
    private final @NotNull PetEggInstance petEggInstance;

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PRSounds sounds = INSTANCE.getSounds();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    private boolean wasHatched;

    public PetEggGUI(@NotNull PetEggInstance petEggInstance) {
        super("pet_egg");
        this.takePane = new StaticPane(9, this.getRows(), Pane.Priority.NORMAL);
        this.cancelPane = new StaticPane(9, this.getRows(), Pane.Priority.NORMAL);
        this.petEggInstance = petEggInstance;
        this.wasHatched = petEggInstance.isHatched();

        this.initialize();
    }

    public void reload() {
        if (!wasHatched) {
            this.takePane.clear();
            this.fill();
            this.update();
            wasHatched = petEggInstance.isHatched();
        }
    }

    @Override
    protected void fill() {
        final boolean hatched = petEggInstance.isHatched();

        if (hatched)
            this.setButton(takePane, "hatched", new TagResolver[0], event -> {
                event.setCancelled(true);
                final Player clicker = (Player) event.getWhoClicked();
                final UUID clickerId = clicker.getUniqueId();
                if (!petEggInstance.tryBeginOpening()) return;

                final PetImplTypeConfig rewardType;
                try {
                    rewardType = petEggInstance.getTier().rollPetType();
                } catch (RuntimeException exception) {
                    petEggInstance.resetOpening();
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PET,
                            "Failed to select a pet reward for egg tier " + petEggInstance.getPetEgg().getTierId(),
                            exception
                    );
                    clicker.sendMessage(ColorUtils.color("<red>Unable to hatch this egg. Please contact staff."));
                    return;
                }

                PlayerPetFactory.getNewPet(rewardType, clickerId)
                        .whenComplete((playerPet, throwable) -> taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                            if (throwable != null) {
                                petEggInstance.resetOpening();
                                DEBUG_LOGGER.error(
                                        DebugSourceImpl.PET,
                                        "Failed to create a pet reward for egg tier " + petEggInstance.getPetEgg().getTierId(),
                                        throwable
                                );
                                clicker.sendMessage(ColorUtils.color("<red>Unable to hatch this egg. Please try again."));
                                return;
                            }

                            final PlanetInstance planetInstance = petEggInstance.getPlanetInstance();
                            if (!clicker.isOnline() || !planetInstance.getSpawnedPetEggs().contains(petEggInstance)) {
                                petEggInstance.resetOpening();
                                return;
                            }

                            final ItemStack petItem = playerPet.getItem();
                            if (!InvUtils.canFit(clicker.getInventory(), petItem)) {
                                petEggInstance.resetOpening();
                                clicker.sendMessage(ColorUtils.color(PRMessages.PLANET_PET_EGG_PICKUP_INVENTORY_FULL.get()));
                                sounds.get("planet-pet-egg-pickup-inventory-full").play(clicker);
                                return;
                            }

                            final PRPlayer prPlayer = playerManager.getFromCache(clickerId);
                            if (prPlayer == null) {
                                petEggInstance.resetOpening();
                                DEBUG_LOGGER.error(
                                        DebugSourceImpl.PLAYER_DATA,
                                        clicker,
                                        "Player data unavailable while collecting hatched pet"
                                );
                                return;
                            }

                            clicker.closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                            // Keep the egg persisted until all cracking stages finish.
                            // The opening flag prevents other players from claiming or returning it.
                            taskScheduler.schedule(new PetEggHatchedPickupTask(INSTANCE, petEggInstance, () -> {
                                petEggInstance.delete();

                                PlayerItemDelivery.deliver(prPlayer, List.of(petItem));

                                clicker.sendMessage(ColorUtils.color(
                                        PRMessages.PLANET_PET_EGG_PICKUP_SUCCESS.get(),
                                        Placeholder.component("pet_display", ColorUtils.color(playerPet.getDisplayName()))
                                ));
                                sounds.get("planet-pet-egg-pickup-success").play(clicker);
                            }));
                        })));
            });
        else this.setHatchingButton();

        this.setButton(cancelPane, "take_out", new TagResolver[0], event -> {
            event.setCancelled(true);
            final Player clicker = (Player) event.getWhoClicked();
            if (!petEggInstance.tryBeginOpening()) return;

            // InventoryClickEvent is still being processed. Close it next tick, not in the listener.
            taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                if (!clicker.isOnline() || !petEggInstance.getPlanetInstance()
                        .getSpawnedPetEggs()
                        .contains(petEggInstance)) {
                    petEggInstance.resetOpening();
                    return;
                }

                final ItemStack itemStack = petEggInstance.getTier().item().getItemStack(1);
                if (!InvUtils.canFit(clicker.getInventory(), itemStack)) {
                    petEggInstance.resetOpening();
                    clicker.sendMessage(ColorUtils.color(PRMessages.PLANET_PET_EGG_PICKUP_INVENTORY_FULL.get()));
                    sounds.get("planet-pet-egg-pickup-inventory-full").play(clicker);
                    return;
                }

                final PRPlayer prPlayer = playerManager.getFromCache(clicker.getUniqueId());
                if (prPlayer == null) {
                    petEggInstance.resetOpening();
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLAYER_DATA,
                            clicker,
                            "Player data unavailable while returning pet egg"
                    );
                    return;
                }

                clicker.closeInventory(InventoryCloseEvent.Reason.PLUGIN);
                petEggInstance.delete();
                PlayerItemDelivery.deliver(prPlayer, List.of(itemStack));
            }));
        });

        this.addPane(Slot.fromIndex(0), takePane);
        this.addPane(Slot.fromIndex(0), cancelPane);
    }

    private void setHatchingButton() {
        this.setButton(
                takePane,
                "not_hatched",
                new TagResolver[]{
                        Placeholder.parsed(
                                "time",
                                TimeUtils.formatTime((petEggInstance.getPetEgg().getHatchTimestamp() - System.currentTimeMillis()) / 1000)
                        )
                },
                event -> event.setCancelled(true)
        );
    }
}
