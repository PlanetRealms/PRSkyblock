package gg.mylittleplanet.skyblock.ability;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public interface AbilityValueApplyTracker<T extends Ability, V> {
    @NotNull Map<@NotNull T, @NotNull V> getAppliedValues();

    default void trackAppliedValue(@NotNull T ability, @NotNull V value) {
        this.getAppliedValues().put(ability, value);
    }

    default void unTrackAppliedValue(@NotNull T ability) {
        this.getAppliedValues().remove(ability);
    }

    default @Nullable V getAppliedValue(@NotNull T ability) {
        return this.getAppliedValues().get(ability);
    }
}
