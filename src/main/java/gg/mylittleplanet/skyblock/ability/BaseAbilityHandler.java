package gg.mylittleplanet.skyblock.ability;

import org.jetbrains.annotations.NotNull;

public abstract class BaseAbilityHandler<T extends BaseAbility, C extends BaseAbilityContext<T>> {

    public abstract void apply(@NotNull T ability, @NotNull C context);

    public void unApply(@NotNull T ability, @NotNull C context) {
    }

    public int compare(@NotNull C context, @NotNull T ability, @NotNull T other) {
        return 0;
    }

    public abstract boolean isComparable();
    public abstract boolean isApplyOnEquip();

    public boolean isCorrectType(@NotNull C context, @NotNull T ability) {
        return true;
    }
}
