package com.planetrealms.skyblock.player.pet.egg.gui;

import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.lost_items.PlayerItemDelivery;
import com.planetrealms.skyblock.player.pet.PlayerPetFactory;
import com.planetrealms.skyblock.player.pet.config.PetConfig;
import com.planetrealms.skyblock.player.pet.egg.PetEggInstance;
import com.planetrealms.skyblock.player.pet.egg.task.PetEggHatchedPickupTask;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.InvUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

public class PetEggGUI extends ConfigChestGUI {
    private final StaticPane takePane;
    private final StaticPane cancelPane;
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
                final HumanEntity clicker = event.getWhoClicked();
                final UUID clickerId = clicker.getUniqueId();

                event.setCancelled(true);

                PlayerPetFactory.getRandomPet(clickerId)
                        .thenAccept(playerPet -> taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                            clicker.closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                            final ItemStack petItem = playerPet.getItem();
                            if (!InvUtils.canFit(clicker.getInventory(), petItem)) {
                                clicker.sendMessage(ColorUtils.color(PRMessages.PLANET_PET_EGG_PICKUP_INVENTORY_FULL.get()));
                                sounds.get("planet-pet-egg-pickup-inventory-full").play(clicker);
                                return;
                            }

                            final PRPlayer prPlayer = playerManager.getFromCache(clickerId);
                            if (prPlayer == null) {
                                DEBUG_LOGGER.error(
                                        DebugSourceImpl.PLAYER_DATA,
                                        clicker,
                                        "Player data unavailable while collecting hatched pet"
                                );
                                return;
                            }

                            final PlanetInstance planetInstance = petEggInstance.getPlanetInstance();

                            // stop listening for pet egg clicks at this point
                            planetInstance.getPlanetData().removePetEgg(petEggInstance.getPetEgg());
                            planetInstance.removePetEggInstance(petEggInstance);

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
            final Player clicker = (Player) event.getWhoClicked();

            taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                event.setCancelled(true);
                clicker.closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                final PRPlayer prPlayer = playerManager.get(clicker);
                if (prPlayer == null) {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLAYER_DATA,
                            clicker,
                            "Player data unavailable while returning pet egg"
                    );
                    return;
                }

                petEggInstance.delete();
                PlayerItemDelivery.deliver(prPlayer, List.of(PetConfig.Egg.ITEM.get().getItemStack(1)));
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
