package com.planetrealms.skyblock.player.pet.egg.gui;

import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.gui.GUIConfig;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.pet.PlayerPetFactory;
import com.planetrealms.skyblock.player.pet.config.PetConfig;
import com.planetrealms.skyblock.player.pet.config.PetImplTypeConfig;
import com.planetrealms.skyblock.player.pet.egg.PetEgg;
import com.planetrealms.skyblock.player.pet.egg.PetEggTier;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.InvUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Details for one persistent hatch slot. A per-egg CAS protects against duplicate
 * rewards when the same slot is opened through multiple inventory views.
 */
@NotNullByDefault
public class PetEggGUI extends ConfigChestGUI {
    private final PRPlayer player;
    private final PetEgg egg;
    private final int slot;
    private final ItemStack eggItem;
    private final StaticPane actionsPane;
    private final PRSounds sounds = INSTANCE.getSounds();

    public PetEggGUI(PRPlayer player, PetEgg egg, int slot) {
        super("pet_egg");
        this.player = player;
        this.egg = egg;
        this.slot = slot;
        final PetEggTier tier = PetConfig.Egg.getTier(egg.getTierId());
        this.eggItem = tier.item().getItemStack();
        this.actionsPane = new StaticPane(9, this.getRows(), Pane.Priority.HIGH);

        this.addResolver(Placeholder.parsed("tier", tier.displayName()));
        this.initialize();
        this.runRefreshTask();
    }

    @Override
    protected void fill() {
        this.drawButtons();
        this.addPane(Slot.fromIndex(0), this.actionsPane);
    }

    private boolean isCurrentEgg() {
        return this.player.getSlottedEggs().get(this.slot) == this.egg;
    }

    private void drawButtons() {
        this.actionsPane.clear();
        final GUIConfig.GUIButton status = this.items.get(this.egg.isHatched() ? "hatched" : "not_hatched");
        final String time = TimeUtils.formatTime(
                Math.max(0L, (this.egg.getHatchTimestamp() - System.currentTimeMillis() + 999) / 1000)
        );
        final int bonus = Math.round((this.egg.getHatchSpeedMultiplier() - 1) * 100);
        final ConfigItemBuilder statusItem = status.itemBuilder().clone()
                .setTypeFrom(this.eggItem)
                .addTagResolvers(
                        Placeholder.parsed("time", time),
                        Placeholder.parsed("bonus", String.valueOf(bonus)),
                        Placeholder.parsed("chance", String.valueOf(this.egg.getChance()))
                );
        for (int buttonSlot : status.slots()) {
            this.actionsPane.addItem(
                    GuiButton.of(
                            statusItem.builder().hideFlags(),
                            event -> {
                                event.setCancelled(true);
                                if (this.egg.isHatched()) this.claim((Player) event.getWhoClicked());
                            }
                    ),
                    Slot.fromIndex(buttonSlot)
            );
        }

        this.setButton(this.actionsPane, "take_out", new TagResolver[0], event -> {
            event.setCancelled(true);
            this.returnEgg((Player) event.getWhoClicked());
        });
    }

    private void claim(Player clicker) {
        if (!this.isCurrentEgg() || !this.egg.isHatched() || !this.egg.tryBeginOpening()) return;

        if (!this.egg.isHatchSuccessful()) {
            INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
                if (!this.player.getSlottedEggs().remove(this.slot, this.egg)) {
                    this.egg.resetOpening();
                    return;
                }

                if (!clicker.isOnline()) return;
                clicker.closeInventory(InventoryCloseEvent.Reason.PLUGIN);
                clicker.sendMessage(ColorUtils.color(
                        PRMessages.PLAYER_PET_EGG_FAILED.get(),
                        Placeholder.parsed("chance", String.valueOf(this.egg.getChance()))
                ));
                this.sounds.get("player-pet-egg-failed").play(clicker);
            }));
            return;
        }

        // Avoid creating a persistent pet reward when the inventory is already full.
        if (clicker.getInventory().firstEmpty() == -1) {
            this.egg.resetOpening();
            this.inventoryFull(clicker);
            return;
        }

        final PetImplTypeConfig rewardType;
        try {
            rewardType = PetConfig.Egg.getTier(this.egg.getTierId()).rollPetType();
        } catch (RuntimeException exception) {
            this.egg.resetOpening();
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PET,
                    "Failed to select a pet reward for egg tier " + this.egg.getTierId(),
                    exception
            );
            clicker.sendMessage(ColorUtils.color("<red>Unable to hatch this egg. Please contact staff."));
            return;
        }

        final UUID playerId = clicker.getUniqueId();
        PlayerPetFactory.getNewPet(rewardType, playerId).whenComplete((pet, throwable) ->
                INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
                    if (throwable != null) {
                        this.egg.resetOpening();
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PET,
                                "Failed to create a pet reward for egg tier " + this.egg.getTierId(),
                                throwable
                        );
                        if (clicker.isOnline())
                            clicker.sendMessage(ColorUtils.color("<red>Unable to hatch this egg. Please try again."));
                        return;
                    }

                    if (!clicker.isOnline() || !this.isCurrentEgg()) {
                        this.egg.resetOpening();
                        return;
                    }

                    final ItemStack rewardItem = pet.getItem();
                    if (!InvUtils.canFit(clicker.getInventory(), rewardItem)) {
                        this.egg.resetOpening();
                        this.inventoryFull(clicker);
                        return;
                    }
                    if (!this.player.getSlottedEggs().remove(this.slot, this.egg)) {
                        this.egg.resetOpening();
                        return;
                    }

                    clicker.closeInventory(InventoryCloseEvent.Reason.PLUGIN);
                    clicker.getInventory().addItem(rewardItem).values().forEach(item ->
                            this.player.addLostItems(List.of(item))
                    );
                    clicker.sendMessage(ColorUtils.color(
                            PRMessages.PLAYER_PET_EGG_HATCHED.get(),
                            Placeholder.component("pet_display", ColorUtils.color(pet.getDisplayName()))
                    ));
                    this.sounds.get("pet-egg-crack").play(clicker);
                    this.sounds.get("player-pet-egg-hatched").play(clicker);
                }))
        );
    }

    private void returnEgg(Player clicker) {
        if (!this.isCurrentEgg() || !this.egg.tryBeginOpening()) return;
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
            if (!clicker.isOnline() || !this.isCurrentEgg()) {
                this.egg.resetOpening();
                return;
            }

            final PetEggTier tier = PetConfig.Egg.getTier(this.egg.getTierId());
            final ItemStack item = tier.getItemStack(1, this.egg.getChance());
            if (!InvUtils.canFit(clicker.getInventory(), item)) {
                this.egg.resetOpening();
                this.inventoryFull(clicker);
                return;
            }
            if (!this.player.getSlottedEggs().remove(this.slot, this.egg)) {
                this.egg.resetOpening();
                return;
            }
            clicker.getInventory().addItem(item).values().forEach(leftover ->
                    this.player.addLostItems(List.of(leftover))
            );
            clicker.sendMessage(ColorUtils.color(
                    PRMessages.PLAYER_PET_EGG_RETURNED.get(),
                    Placeholder.parsed("tier", tier.displayName())
            ));
            this.sounds.get("player-pet-egg-returned").play(clicker);
            new PlayerPetEggSlotsGUI(this.player, clicker).show(clicker);
        }));
    }

    private void inventoryFull(Player clicker) {
        clicker.sendMessage(ColorUtils.color(PRMessages.PLAYER_PET_EGG_INVENTORY_FULL.get()));
        this.sounds.get("player-pet-egg-inventory-full").play(clicker);
    }

    private void runRefreshTask() {
        INSTANCE.getTaskScheduler().schedule(Tasks.timer(INSTANCE, 20L, 20L, ctx -> {
            if (this.getViewerCount() == 0) {
                ctx.cancel();
                return;
            }
            if (!this.isCurrentEgg()) {
                ctx.cancel();
                return;
            }
            this.drawButtons();
            this.update();
        }));
    }
}
