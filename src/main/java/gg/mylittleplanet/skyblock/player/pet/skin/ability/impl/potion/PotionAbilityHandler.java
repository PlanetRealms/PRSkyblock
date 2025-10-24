package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.potion;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PotionAbilityHandler extends PetSkinAbilityHandler<PotionAbility, PotionAbilityContext> {

    @Override
    public void apply(@NotNull PotionAbility ability, @NotNull PotionAbilityContext context) {
        final MLPPlayer mlpPlayer = context.getPetInstance().getPlayer();
        final Player player = mlpPlayer.getOnlinePlayer();

        final PotionAbilityTask task = new PotionAbilityTask(player, ability);
        INSTANCE.getTaskScheduler().schedule(task);

        context.getAppliedValues().computeIfAbsent(ability, k -> new ArrayList<>()).add(task);
    }

    @Override
    public void unApply(@NotNull PotionAbility ability, @NotNull PotionAbilityContext context) {
        final MLPPlayer mlpPlayer = context.getPetInstance().getPlayer();
        final Player player = mlpPlayer.getOnlinePlayer();

        final var appliedPotions = context.getAppliedValues();
        if (!appliedPotions.containsKey(ability)) return;

        final List<PotionAbilityTask> tasks = appliedPotions.get(ability);
        for (PotionAbilityTask task : tasks) {
            task.setActive(false);
            player.removePotionEffect(task.getAbility().getEffectType());
        }
    }

    @Override
    public int compare(@NotNull PotionAbilityContext context, @NotNull PotionAbility ability, @NotNull PotionAbility other) {
        return Integer.compare(ability.getAmplifier(), other.getAmplifier());
    }

    @Override
    public boolean isComparable() {
        return true;
    }

    @Override
    public boolean isApplyOnEquip() {
        return true;
    }
}
