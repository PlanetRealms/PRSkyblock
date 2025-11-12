package gg.mylittleplanet.skyblock.ability.execution;

import gg.mylittleplanet.skyblock.ability.Ability;
import gg.mylittleplanet.skyblock.ability.AbilityValueApplyTracker;
import org.jetbrains.annotations.NotNull;

/**
 * Executor for applying and unapplying abilities within a given execution context.
 *
 * @param <T> the type of Ability
 * @param <C> the type of AbilityExecutionContext
 */
public abstract class AbilityExecutor<T extends Ability, C extends AbilityExecutionContext<T>> {

    /**
     * Applies the given ability within the specified context.
     *
     * @param ability the ability to apply
     * @param context the execution context
     */
    public abstract boolean apply(@NotNull T ability, @NotNull C context);

    /**
     * Unapplies the given ability within the specified context.
     *
     * @param ability the ability to unapply
     * @param context the execution context
     *
     * @implNote If the value applied in {@link #apply(Ability, AbilityExecutionContext)} needs to be
     * retrieved here, {@link AbilityValueApplyTracker} and it's methods should be used.
     */
    public void unApply(@NotNull T ability, @NotNull C context) {
    }

    /**
     * Compares two abilities within the specified context to decide which one is better for the applicant.
     *
     * @param context the execution context
     * @param ability the first ability to compare
     * @param other   the second ability to compare
     * @return a negative integer, zero, or a positive integer as the first ability is less than, equal to,
     *         or greater than the second ability
     */
    public int compare(@NotNull C context, @NotNull T ability, @NotNull T other) {
        return 0;
    }

    /**
     * Indicates whether this executor supports comparison of abilities.
     *
     * @return true if comparison is supported, false otherwise
     */
    public abstract boolean isComparable();

    /**
     * Indicates whether the ability should be applied straight away when it's equipped.
     * If not, the ability will be applied when needed (e.g., on an event).
     */
    public abstract boolean isApplyOnEquip();

    /**
     * Checks if the ability is of the correct type for this executor within the specified context.
     * This can be useful when we have one ability with multiple types (e.g., SPEED ability for walking and flying).
     *
     * @param context the execution context
     * @param ability the ability to check
     * @return true if the ability is of the correct type, false otherwise
     */
    public boolean isCorrectType(@NotNull C context, @NotNull T ability) {
        return true;
    }
}
