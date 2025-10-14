package gg.mylittleplanet.skyblock.requirement;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a requirement that can be checked against an object of type T,
 * and provides actions to run when the requirement is not met.
 *
 * @param <T> the type of object this requirement checks
 */
public interface ActionRequirement<T extends RequirementContext, V> extends Requirement<T> {

    /**
     * Returns the actions that should be run when the requirement is not met but
     * yet is tried to be passed.
     * @return the list of actions to run when the requirement is not met
     */
    @NotNull List<@NotNull String> getNotMetActions();

    default @NotNull List<@NotNull String> getParsedNotMetActions() {
        final Map<String, String> resolvers = new HashMap<>();
        for (Map.Entry<String, String> entry : this.getPlaceholders().entrySet()) {
            resolvers.put(
                    "<" + entry.getKey() + ">", entry.getValue()
            );
        }

        final List<String> newActions = new ArrayList<>(this.getNotMetActions());
        newActions.replaceAll(action -> {
            for (Map.Entry<String, String> entry : resolvers.entrySet()) {
                action = action.replace(entry.getKey(), entry.getValue());
            }

            return action;
        });

        return newActions;
    }

    /**
     * Gets the progress towards meeting this requirement for the given object.
     * The progress is represented as a float between 0.0 (not met) and 1.0 (fully met).
     *
     * @param object the object to check the progress for
     * @return a float representing the progress towards meeting the requirement
     */
    float getProgress(@NotNull T object);

    /**
     * Gets the current value related to this requirement for the given object.
     * This can be used to provide more context about the requirement's status.
     *
     * @param object the object to get the current value for
     * @return the current value related to this requirement, or null if not applicable
     */
    @Nullable V getCurrentValue(@NotNull T object);

    /**
     * Gets a string representation of the current value related to this requirement
     * for the given object. This is useful for displaying the current status of the
     * requirement in a user-friendly format.
     *
     * @param object the object to get the current value string for
     * @return a string representing the current value related to this requirement
     */
    @NotNull String getCurrentValueString(@NotNull T object);

    /**
     * Gets a map of overridable keys, along with an object.
     * This object should be the type being used for that key.
     * @return template key->object map
     */
    @NotNull Map<@NotNull String, @NotNull Object> getTemplateMap();

    /**
     * Sets the template value related to this requirement for the given object.
     * This is used for templates.
     *
     * @param value The value to set
     */
    void setTemplateValue(@NotNull String key, @NotNull Object value);
}
