package com.planetrealms.skyblock.ability.execution;

import com.planetrealms.skyblock.ability.Ability;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * The context in which an ability is executed.
 * Will contain an info for the handler to use when executing the ability.
 * And can also be used to receive an output back from the handler after it's finished executing.
 *
 * @param <T> The type of ability.
 */
@RequiredArgsConstructor
@Getter
public abstract class AbilityExecutionContext<T extends Ability> {
    private final @NotNull Class<T> abilityClass;
}
