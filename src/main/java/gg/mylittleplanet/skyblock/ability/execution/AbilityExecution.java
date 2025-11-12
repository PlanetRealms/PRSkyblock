package gg.mylittleplanet.skyblock.ability.execution;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * Represents the execution of an ability with its associated context.
 */
@RequiredArgsConstructor
@Getter
public class AbilityExecution {
    private final @NotNull AbilityExecutionContext<?> context;
}
