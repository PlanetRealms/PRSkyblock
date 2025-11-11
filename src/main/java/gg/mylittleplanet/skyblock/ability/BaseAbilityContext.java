package gg.mylittleplanet.skyblock.ability;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
@Getter
public abstract class BaseAbilityContext<T extends BaseAbility> {
    private final @NotNull Class<T> abilityClass;
}
