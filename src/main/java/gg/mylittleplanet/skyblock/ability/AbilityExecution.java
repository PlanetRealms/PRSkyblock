package gg.mylittleplanet.skyblock.ability;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
@Getter
public class AbilityExecution<T extends Ability, C extends AbilityContext<T>> {
    private final @NotNull C context;
}
