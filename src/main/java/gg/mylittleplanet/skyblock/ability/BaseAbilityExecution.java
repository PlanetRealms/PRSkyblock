package gg.mylittleplanet.skyblock.ability;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
@Getter
public class BaseAbilityExecution<T extends BaseAbility, C extends BaseAbilityContext<T>> {
    private final @NotNull C context;
}
