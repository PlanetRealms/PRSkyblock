package gg.mylittleplanet.skyblock.ability.execution;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
@Getter
public class AbilityExecution {
    private final @NotNull AbilityExecutionContext<?> context;
}
