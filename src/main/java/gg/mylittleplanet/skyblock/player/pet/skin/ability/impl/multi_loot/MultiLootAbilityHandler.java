package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.multi_loot;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.jetbrains.annotations.NotNull;

public class MultiLootAbilityHandler extends PetSkinAbilityHandler<MultiLootAbility, MultiLootAbilityContext> {

    @Override
    public void apply(@NotNull MultiLootAbility ability, @NotNull MultiLootAbilityContext context) {
        context.setNewLootLoops(context.getNewLootLoops() + ability.getAmount());
    }

    @Override
    public int compare(@NotNull MultiLootAbilityContext context, @NotNull MultiLootAbility ability, @NotNull MultiLootAbility other) {
        return Integer.compare(ability.getAmount(), other.getAmount());
    }

    @Override
    public boolean isComparable() {
        return true;
    }

    @Override
    public boolean isApplyOnEquip() {
        return false;
    }

    @Override
    public boolean isCorrectType(@NotNull MultiLootAbilityContext context, @NotNull MultiLootAbility ability) {
        return ability.getLootType() == context.getLootType();
    }
}
