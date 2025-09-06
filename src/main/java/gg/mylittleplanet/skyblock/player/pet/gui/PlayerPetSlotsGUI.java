package gg.mylittleplanet.skyblock.player.pet.gui;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.skyblock.gui.ConfigChestInventory;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.PlayerPet;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.config.PetConfig;
import gg.mylittleplanet.skyblock.player.pet.item.PetItem;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import gg.mylittleplanet.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerPetSlotsGUI extends ConfigChestInventory {
    private final OutlinePane petsPane;
    private final OutlinePane unlockedPane;
    private final OutlinePane lockedPane;

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    private final @NotNull MLPPlayer player;
    private final int unlockedSlots;

    public PlayerPetSlotsGUI(@NotNull MLPPlayer player, @NotNull HumanEntity bukkitPlayer) {
        super("player_pet_slots");

        this.unlockedSlots = PermissionUtils.getAmount(bukkitPlayer, "mlp.player.pet.slots", 0);

        this.petsPane = new OutlinePane(0, 0, 9, this.getRows(), Pane.Priority.HIGH);
        this.unlockedPane = new OutlinePane(0, 0, 9, this.getRows(), Pane.Priority.NORMAL);
        this.lockedPane = new OutlinePane(0, 0, 9, this.getRows(), Pane.Priority.LOWEST);

        this.petsPane.applyMask(this.mask);
        this.unlockedPane.applyMask(this.mask);
        this.lockedPane.applyMask(this.mask);

        this.player = player;
    }

    @Override
    protected void fill() {
        player.getSlottedPets().entrySet().stream()
                .sorted(Comparator.comparingInt(Map.Entry::getKey))
                .map(Map.Entry::getValue)
                .map(pet -> player.getSpawnedPets().stream()
                        .anyMatch(playerPetInstance -> playerPetInstance.getPlayerPet().equals(pet))
                        ? this.getPetSpawnedButton(pet)
                        : this.getPetUnSpawnedButton(pet)
                )
                .forEach(petsPane::addItem);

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

            if (!PetItem.PDC.INSTANCE.has(itemStack.getItemMeta())) return;

            final int freeSlot = unlockedSlots - petsPane.getItems().size();
            System.out.println("FREE SLOT = " + freeSlot);
            if (freeSlot < 0) {
                // FIXME send sound and msg
                System.out.println("ALL SLOTS FULL");
                return;
            }

            clicker.getInventory().removeItem(itemStack);

            // FIXME after update method is changed we can remove this
            petsPane.clear();
            lockedPane.clear();
            unlockedPane.clear();

            player.getSlottedPets().put(freeSlot, PlayerPet.fromItem(itemStack));
            this.update();
        });
    }

    private GuiItem getPetUnSpawnedButton(@NotNull PlayerPet pet) {
        final ConfigItemBuilder typeBuilder = pet.getTypeConfig().item();
        return new GuiItem(this.config.items().get("pet_unspawned").itemBuilder().clone()
                .setMaterial(typeBuilder.getMaterial())
                .setCustomModel(typeBuilder.getCustomModel())
                .setTagResolvers(
                        Placeholder.component("pet_display", ColorUtils.color(pet.getTypeConfig().display()))
                )
                .builder()
                .hideFlags()
                .build(), event -> event.setCancelled(true)
        );
    }

    private GuiItem getPetSpawnedButton(@NotNull PlayerPet pet) {
        final ConfigItemBuilder typeBuilder = pet.getTypeConfig().item();
        return new GuiItem(this.config.items().get("pet_spawned").itemBuilder().clone()
                .setMaterial(typeBuilder.getMaterial())
                .setCustomModel(typeBuilder.getCustomModel())
                .setTagResolvers(
                        Placeholder.component("pet_display", ColorUtils.color(pet.getTypeConfig().display()))
                )
                .builder()
                .addEnchantment(Enchantment.UNBREAKING, 1)
                .hideFlags()
                .build(),
                event -> {
                    event.setCancelled(true);
                    final HumanEntity clicker = event.getWhoClicked();

                    if (event.isRightClick()) {
                        new PlayerPetManageGUI(player, pet).show(clicker);
                        return;
                    }

                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        clicker.closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                        // FIXME spawn the pet and unspawn the currently spawned
                        player.getSpawnedPets().forEach(PlayerPetInstance::kill);
                        player.getSpawnedPets().clear();

                       PlayerPetInstance.newInstance(player, pet);
                    }));
                }
        );
    }
}
