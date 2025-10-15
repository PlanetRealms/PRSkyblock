package gg.mylittleplanet.skyblock.player.pet.skin.ability;

import org.jetbrains.annotations.NotNull;

public abstract class PetSkinAbilityHandler<T extends PetSkinAbility, C extends PetSkinAbilityContext<T>> {

    public void handle(@NotNull T ability, @NotNull C context) {
        if (ability.shouldActivate())
            this.handleIfChancePass(ability, context);
    }

    protected abstract void handleIfChancePass(@NotNull T ability, @NotNull C context);
}
