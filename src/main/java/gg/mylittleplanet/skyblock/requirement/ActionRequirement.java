package gg.mylittleplanet.skyblock.requirement;

import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Represents a requirement that can be checked against an object of type T,
 * and provides actions to run when the requirement is not met.
 *
 * @param <T> the type of object this requirement checks
 */
public interface ActionRequirement<T extends RequirementContext> extends Requirement<T> {

    /**
     * Returns the actions that should be run when the requirement is not met but
     * yet is tried to be passed.
     * @return the list of actions to run when the requirement is not met
     */
    @NotNull List<@NotNull String> getNotMetActions();
}
