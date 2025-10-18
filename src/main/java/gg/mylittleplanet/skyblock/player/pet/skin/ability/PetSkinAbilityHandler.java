package gg.mylittleplanet.skyblock.player.pet.skin.ability;

import org.jetbrains.annotations.NotNull;

public abstract class PetSkinAbilityHandler<T extends PetSkinAbility<T>, C extends PetSkinAbilityContext<T>> {

    public abstract void handle(@NotNull T ability, @NotNull C context);
}
