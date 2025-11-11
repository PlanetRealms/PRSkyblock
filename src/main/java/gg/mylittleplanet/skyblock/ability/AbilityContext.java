package gg.mylittleplanet.skyblock.ability;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
@Getter
public abstract class AbilityContext<T extends Ability> {
    private final @NotNull Class<T> abilityClass;
}
