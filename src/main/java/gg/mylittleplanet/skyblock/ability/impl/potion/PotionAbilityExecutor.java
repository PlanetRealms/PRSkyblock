package gg.mylittleplanet.skyblock.ability.impl.potion;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import org.jetbrains.annotations.NotNull;

public class PotionAbilityExecutor extends AbilityExecutor<PotionAbility, PotionAbilityExecutionContext> {

    @Override
    public void apply(@NotNull PotionAbility ability, @NotNull PotionAbilityExecutionContext context) {
        final LivingEntity entity = context.getEntity();

        entity.addPotionEffect(new PotionEffect(ability.getEffectType(), PotionEffect.INFINITE_DURATION, ability.getAmplifier()));
    }

    @Override
    public void unApply(@NotNull PotionAbility ability, @NotNull PotionAbilityExecutionContext context) {
        final LivingEntity entity = context.getEntity();

        entity.removePotionEffect(ability.getEffectType());
    }

    @Override
    public int compare(@NotNull PotionAbilityExecutionContext context, @NotNull PotionAbility ability, @NotNull PotionAbility other) {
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
