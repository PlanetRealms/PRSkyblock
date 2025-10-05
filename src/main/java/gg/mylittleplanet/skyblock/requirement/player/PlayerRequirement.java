package gg.mylittleplanet.skyblock.requirement.player;

import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@RequiredArgsConstructor
@Getter
public abstract class PlayerRequirement<V> implements ActionRequirement<PlayerRequirementContext, V> {
    private final @NotNull String metDescription;
    private final @NotNull String notMetDescription;
    private final @NotNull List<@NotNull String> notMetActions;
}
