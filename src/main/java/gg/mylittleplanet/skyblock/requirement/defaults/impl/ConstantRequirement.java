package gg.mylittleplanet.skyblock.requirement.defaults.impl;

import gg.mylittleplanet.skyblock.requirement.player.PlayerRequirement;
import gg.mylittleplanet.skyblock.requirement.player.PlayerRequirementContext;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * A requirement that always returns the same result regardless of context.
 * Useful for conditional logic or as placeholders in requirement chains.
 */
@Getter
public class ConstantRequirement extends PlayerRequirement {
    private final boolean result;

    public ConstantRequirement(@NotNull String metDescription,
                               @NotNull String notMetDescription,
                               @NotNull List<@NotNull String> notMetActions,
                               boolean result
    ) {
        super(metDescription, notMetDescription, notMetActions);
        this.result = result;
    }

    @Override
    public boolean isMet(@NotNull PlayerRequirementContext context) {
        return result;
    }
}
