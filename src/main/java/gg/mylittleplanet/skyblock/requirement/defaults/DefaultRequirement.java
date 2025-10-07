package gg.mylittleplanet.skyblock.requirement.defaults;

import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@RequiredArgsConstructor
@Getter
public abstract class DefaultRequirement<V> implements ActionRequirement<EmptyRequirementContext, V> {
    private final @NotNull String metDescription;
    private final @NotNull String notMetDescription;
    private final @NotNull List<@NotNull String> notMetActions;
}
