package gg.mylittleplanet.skyblock.ability.execution;

import gg.mylittleplanet.skyblock.ability.Ability;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
@Getter
public abstract class AbilityExecutionContext<T extends Ability> {
    private final @NotNull Class<T> abilityClass;
}
