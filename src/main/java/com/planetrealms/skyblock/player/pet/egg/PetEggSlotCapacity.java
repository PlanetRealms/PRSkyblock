package com.planetrealms.skyblock.player.pet.egg;

import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.toolkit.utils.PermissionUtils;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNullByDefault;

@NotNullByDefault
public final class PetEggSlotCapacity {
    private PetEggSlotCapacity() {
    }

    /**
     * Permission nodes grant the base capacity. CUSTOM_ATTRIBUTE abilities (including
     * equipped pets and skins) can add flat bonuses via "pet_egg_slots_bonus".
     * Existing jobs beyond the current limit remain accessible, but new eggs
     * can only be inserted into currently unlocked slots.
     */
    public static int getUnlockedSlots(PRPlayer player, HumanEntity bukkitPlayer, int maxSlots) {
        final int base = Math.max(1, PermissionUtils.getAmount(bukkitPlayer, "pr.player.pet.egg.slots", 1));
        final double bonus = player.getAttributes().getPetEggSlotsBonus().getValue().getFinalAmount();
        return Math.min(maxSlots, Math.max(0, base + Math.max(0, (int) Math.floor(bonus))));
    }
}
