package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.potion;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.jetbrains.annotations.NotNull;

public class PotionAbilityHandler extends PetSkinAbilityHandler<PotionAbility, PotionAbilityContext> {

    @Override
    public void apply(@NotNull PotionAbility ability, @NotNull PotionAbilityContext context) {
        final MLPPlayer mlpPlayer = context.getPetInstance().getPlayer();
        final Player player = mlpPlayer.getOnlinePlayer();

        player.addPotionEffect(new PotionEffect(ability.getEffectType(), PotionEffect.INFINITE_DURATION, ability.getAmplifier()));
    }

    @Override
    public void unApply(@NotNull PotionAbility ability, @NotNull PotionAbilityContext context) {
        final MLPPlayer mlpPlayer = context.getPetInstance().getPlayer();
        final Player player = mlpPlayer.getOnlinePlayer();

        player.removePotionEffect(ability.getEffectType());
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
