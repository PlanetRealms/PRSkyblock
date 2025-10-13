package gg.mylittleplanet.skyblock.requirement;

import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Represents a requirement that can be checked against an object of type T.
 * This interface defines methods to check if the requirement is met and to get a description of the requirement.
 *
 * @param <T> the type of object that the requirement will be checked against
 */
public interface Requirement<T extends RequirementContext> {

    /**
     * Checks if the requirement is met for the given object.
     *
     * @param object the object to check against the requirement
     * @return true if the requirement is met, false otherwise
     */
    boolean isMet(@NotNull T object);

    /**
     * Gets a description of the requirement.
     *
     * @return a string describing the requirement
     */
    @NotNull String getMetDescription();

    /**
     * Gets a description of the requirement when it is not met.
     *
     * @return a string describing the requirement when it is not met
     */
    @NotNull String getNotMetDescription();

    @NotNull List<@NotNull TagResolver> getTagResolvers();
}
