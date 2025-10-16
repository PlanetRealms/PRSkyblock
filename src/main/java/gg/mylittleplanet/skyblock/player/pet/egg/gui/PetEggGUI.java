package gg.mylittleplanet.skyblock.player.pet.egg.gui;

import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.commons.utils.TimeUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.player.pet.PlayerPet;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetFactory;
import gg.mylittleplanet.skyblock.player.pet.config.PetConfig;
import gg.mylittleplanet.skyblock.player.pet.config.PetImplTypeConfig;
import gg.mylittleplanet.skyblock.player.pet.egg.PetEggInstance;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PetEggGUI extends ConfigChestGUI {
    private final StaticPane takePane;
    private final StaticPane cancelPane;
    private final @NotNull PetEggInstance petEggInstance;

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final MLPSounds sounds = INSTANCE.getSounds();
    private boolean wasHatched;

    public PetEggGUI(@NotNull PetEggInstance petEggInstance) {
        super("pet_egg");
        this.takePane = new StaticPane(0, 0, 9, this.getRows(), Pane.Priority.NORMAL);
        this.cancelPane = new StaticPane(0, 0, 9, this.getRows(), Pane.Priority.NORMAL);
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
                event.setCancelled(true);
                taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                    clicker.closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                    final PlayerPet playerPet = PlayerPetFactory.getRandomPet();

                    final PetImplTypeConfig typeConfig = playerPet.getTypeConfig();
                    final ItemStack petItem = typeConfig.getItemStack();
                    if (!clicker.getInventory().addItem(petItem).isEmpty()) {
                        clicker.sendMessage(ColorUtils.color(MLPMessages.PLANET_PET_EGG_PICKUP_INVENTORY_FULL.get()));
                        sounds.get("planet-pet-egg-pickup-inventory-full").play(clicker);
                        return;
                    }

                    petEggInstance.delete();

                    clicker.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_PET_EGG_PICKUP_SUCCESS.get(),
                            Placeholder.component("pet_display", ColorUtils.color(playerPet.getDisplayName()))
                    ));
                    sounds.get("planet-pet-egg-pickup-success").play(clicker);
                }));
            });
        else this.setHatchingButton();

        this.setButton(cancelPane, "take_out", new TagResolver[0], event -> {
            final Player clicker = (Player) event.getWhoClicked();

            taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                event.setCancelled(true);
                clicker.closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                // FIXME play pet egg hatch animation task here and only then remove the egg and give the item
                petEggInstance.delete();

                final ItemStack itemStack = PetConfig.Egg.ITEM.get().getItemStack(1);
                if (!clicker.getInventory().addItem(itemStack).isEmpty()) {
                    clicker.sendMessage(ColorUtils.color(MLPMessages.PLANET_PET_EGG_PICKUP_INVENTORY_FULL.get()));
                    sounds.get("planet-pet-egg-pickup-inventory-full").play(clicker);
                }
            }));
        });

        this.addPane(takePane);
        this.addPane(cancelPane);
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
