package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.momentum;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.momentum.MomentumData;
import gg.mylittleplanet.skyblock.player.momentum.booster.TemporaryMomentumBooster;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

public class MomentumTimeAbilityHandler extends PetSkinAbilityHandler<MomentumTimeAbility, MomentumTimeAbilityContext> {

    @Override
    public void apply(@NotNull MomentumTimeAbility ability, @NotNull MomentumTimeAbilityContext context) {
        final MLPPlayer mlpPlayer = context.getPetInstance().getPlayer();
        final MomentumData momentumData = mlpPlayer.getMomentumData();

        final TemporaryMomentumBooster booster = momentumData.createTemporaryBooster(ability.getMultiplier());
        context.getAppliedValues().computeIfAbsent(ability, k -> new ArrayList<>()).add(booster);
    }

    @Override
    public void unApply(@NotNull MomentumTimeAbility ability, @NotNull MomentumTimeAbilityContext context) {
        final MLPPlayer mlpPlayer = context.getPetInstance().getPlayer();
        final MomentumData momentumData = mlpPlayer.getMomentumData();

        final var appliedBoosters = context.getAppliedValues();
        if (!appliedBoosters.containsKey(ability)) return;

        for (TemporaryMomentumBooster booster : appliedBoosters.remove(ability))
            momentumData.removeTemporaryBooster(booster.boosterId());
    }

    @Override
    public int compare(@NotNull MomentumTimeAbilityContext context, @NotNull MomentumTimeAbility ability, @NotNull MomentumTimeAbility other) {
        return Float.compare(ability.getMultiplier(), other.getMultiplier());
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
