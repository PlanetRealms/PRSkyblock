package com.planetrealms.skyblock.player.pet.egg.gui;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.protocol.booster.BoosterType;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.pet.config.PetConfig;
import com.planetrealms.skyblock.player.pet.egg.PetEgg;
import com.planetrealms.skyblock.player.pet.egg.PetEggChancePDC;
import com.planetrealms.skyblock.player.pet.egg.PetEggItemPDC;
import com.planetrealms.skyblock.player.pet.egg.PetEggTier;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
public class PlayerPetEggSlotsGUI extends ConfigChestGUI {
    private final PRPlayer player;
    private final HumanEntity viewer;
    private final PRSounds sounds = INSTANCE.getSounds();
    private final StaticPane eggsPane;
    private final List<Integer> hatchSlots;

    public PlayerPetEggSlotsGUI(PRPlayer player, HumanEntity viewer) {
        super("player_pet_eggs");
        this.player = player;
        this.viewer = viewer;
        this.hatchSlots = this.items.get("locked").slots().stream().sorted().toList();
        this.eggsPane = new StaticPane(9, this.getRows(), Pane.Priority.HIGH);
        this.initialize();
        this.runRefreshTask();
    }

    @Override
    protected void fill() {
        this.drawEggs();
        this.addPane(Slot.fromIndex(0), this.eggsPane);

        this.setOnBottomClick(event -> {
            event.setCancelled(true);
            final ItemStack current = event.getCurrentItem();
            if (current == null || current.getType().isAir()) return;
            final ItemMeta itemMeta = current.getItemMeta();
            if (itemMeta == null) return;

            final String tierId = PetEggItemPDC.INSTANCE.getString(itemMeta);
            if (tierId == null) return;
            final PetEggTier tier = PetConfig.Egg.TIERS.get().get(tierId);
            if (tier == null) return;

            final HumanEntity clicker = event.getWhoClicked();
            final int unlocked = getUnlockedSlots(this.player, clicker, this.hatchSlots.size());
            int freeSlot = -1;
            for (int index = 0; index < unlocked; index++) {
                if (!this.player.getSlottedEggs().containsKey(index)) {
                    freeSlot = index;
                    break;
                }
            }
            if (freeSlot == -1) {
                clicker.sendMessage(ColorUtils.color(PRMessages.PLAYER_PET_EGG_NO_EMPTY_SLOT.get()));
                this.sounds.get("player-pet-egg-no-empty-slot").play(clicker);
                return;
            }

            final float booster = Math.max(0.01f, this.player.getBooster(BoosterType.PET_EGG_HATCH_SPEED));
            final long hatchMillis = (long) Math.ceil(tier.hatchTime() / booster);
            final int chance = PetEggChancePDC.INSTANCE.has(itemMeta)
                    ? PetEggChancePDC.INSTANCE.getInt(itemMeta)
                    : 100;
            final PetEgg egg = new PetEgg(
                    System.currentTimeMillis() + hatchMillis,
                    tierId,
                    booster,
                    chance,
                    ThreadLocalRandom.current().nextInt(100) < chance
            );
            if (this.player.getSlottedEggs().putIfAbsent(freeSlot, egg) != null) return;

            final ItemStack remaining = current.clone();
            remaining.setAmount(current.getAmount() - 1);
            clicker.getInventory().setItem(event.getSlot(), remaining.getAmount() > 0 ? remaining : null);

            this.drawEggs();
            this.update();

            clicker.sendMessage(ColorUtils.color(
                    PRMessages.PLAYER_PET_EGG_ADDED_SLOT.get(),
                    Placeholder.parsed("tier", tier.displayName()),
                    Placeholder.parsed("slot", String.valueOf(freeSlot + 1)),
                    Placeholder.parsed("bonus", String.valueOf(Math.round((booster - 1) * 100)))
            ));
            this.sounds.get("player-pet-egg-added-slot").play(clicker);
        });
    }

    /**
     * Permission nodes grant the base capacity. CUSTOM_ATTRIBUTE abilities (including
     * equipped pets and skins) can add flat bonuses via "pet_egg_slots_bonus".
     * Existing jobs beyond the current limit remain accessible, but new eggs
     * can only be inserted into currently unlocked slots.
     */
    public static int getUnlockedSlots(PRPlayer player, HumanEntity bukkitPlayer, int maxSlots) {
        final int base = Math.max(1, PermissionUtils.getMaxAmount(bukkitPlayer, "pr.player.pet.egg.slots", 1));
        final double bonus = player.getAttributes().getPetEggSlotsBonus().getValue().getFinalAmount();
        return Math.clamp(base + Math.max(0, (int) Math.floor(bonus)), 0, maxSlots);
    }

    private void drawEggs() {
        this.eggsPane.clear();
        final int unlocked = getUnlockedSlots(this.player, this.viewer, this.hatchSlots.size());

        this.setButton(this.eggsPane, "locked", new TagResolver[0], event -> event.setCancelled(true));

        final ConfigItemBuilder empty = this.items.get("empty").itemBuilder();
        for (int i = 0; i < unlocked; i++) {
            this.eggsPane.addItem(
                    GuiButton.of(
                            empty.clone()
                                    .setTagResolvers(Placeholder.parsed("slot", String.valueOf(i + 1)))
                                    .builder()
                                    .hideFlags(),
                            event -> event.setCancelled(true)
                    ),
                    Slot.fromIndex(this.hatchSlots.get(i))
            );
        }

        for (Map.Entry<Integer, PetEgg> entry : this.player.getSlottedEggs().entrySet()) {
            final int slot = entry.getKey();
            if (slot < 0 || slot >= this.hatchSlots.size()) continue;
            final PetEgg egg = entry.getValue();
            this.eggsPane.addItem(this.getEggButton(egg, slot), Slot.fromIndex(this.hatchSlots.get(slot)));
        }
    }

    private GuiItem getEggButton(PetEgg egg, int slot) {
        final PetEggTier tier = PetConfig.Egg.getTier(egg.getTierId());
        final ItemStack eggItem = tier.getItemStack(1, egg.getChance());
        final String time = TimeUtils.formatTime(
                Math.max(0L, (egg.getHatchTimestamp() - System.currentTimeMillis() + 999) / 1000)
        );
        return GuiButton.of(
                this.items.get(egg.isHatched() ? "ready" : "hatching").itemBuilder().clone()
                        .setTypeFrom(eggItem)
                        .setTagResolvers(
                                Placeholder.parsed("tier", tier.displayName()),
                                Placeholder.parsed("slot", String.valueOf(slot + 1)),
                                Placeholder.parsed("chance", String.valueOf(egg.getChance())),
                                Placeholder.parsed("time", time),
                                Placeholder.parsed("bonus", String.valueOf(Math.round((egg.getHatchSpeedMultiplier() - 1) * 100)))
                        )
                        .builder()
                        .hideFlags()
                        .prependLore(eggItem.lore()),
                event -> {
                    event.setCancelled(true);
                    if (this.player.getSlottedEggs().get(slot) != egg) {
                        this.drawEggs();
                        this.update();
                        return;
                    }
                    new PetEggGUI(this.player, egg, slot).show(event.getWhoClicked());
                }
        );
    }

    private void runRefreshTask() {
        INSTANCE.getTaskScheduler().schedule(Tasks.timer(INSTANCE, 20L, 20L, ctx -> {
            if (this.getViewerCount() == 0) {
                ctx.cancel();
                return;
            }
            this.drawEggs();
            this.update();
        }));
    }
}
