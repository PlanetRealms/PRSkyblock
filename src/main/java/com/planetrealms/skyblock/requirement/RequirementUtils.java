package com.planetrealms.skyblock.requirement;

import com.planetrealms.commons.utils.ColorUtils;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Locale;

@UtilityClass
public class RequirementUtils {

    public static @NotNull List<@NotNull TagResolver> parseRequirementPlaceholders(
            @NotNull List<@NotNull Requirement> requirements,
            @NotNull RequirementContext context
    ) {
        final List<TagResolver> resolvers = new ArrayList<>();

        for (int i = 0; i < requirements.size(); i++) {
            final Requirement requirement = requirements.get(i);
            final TagResolver[] requirementPlaceholders = getPlaceholdersOnRequirement(requirement, context);

            resolvers.add(Placeholder.component(
                    "requirement_" + (i + 1),
                    requirement.isMet(context)
                            ? ColorUtils.color(requirement.getMetDescription(), requirementPlaceholders)
                            : ColorUtils.color(requirement.getNotMetDescription(), requirementPlaceholders)
            ));
        }


        resolvers.add(TagResolver.resolver("requirements_progress", (argumentQueue, argContext) -> {
            // Get the requirements they want to sum up for.
            final String papiPlaceholder = argumentQueue.popOr(
                    "requirements progress requires listed requirement indexes"
            ).value();

            final int[] requirementIndexes = List.of(papiPlaceholder.split(",")).stream()
                    .mapToInt(indexString -> {
                        try {
                            return Integer.parseInt(indexString.trim()) - 1;
                        } catch (NumberFormatException e) {
                            return -1;
                        }
                    })
                    .filter(index -> index >= 0 && index < requirements.size())
                    .toArray();

            // Now, we need to calculate the progress of these requirements.
            final List<Requirement> selectedRequirements = new ArrayList<>();
            for (int index : requirementIndexes)
                selectedRequirements.add(requirements.get(index));

            final float averageProgress = getRequirementsProgress(selectedRequirements, context);

            // Finally, return the tag instance to insert the placeholder!
            return Tag.selfClosingInserting(Component.text(formatProgressPercentage(averageProgress)));
        }));

        return resolvers;
    }

    /**
     * Truncate progress to one decimal place without ever rounding up.
     */
    public static @NotNull String formatProgressPercentage(float progress) {
        final double percentage = Math.floor(Math.clamp(progress, 0f, 1f) * 1000f) / 10.0;
        return String.format(Locale.ROOT, "%.1f", percentage);
    }

    public static float getRequirementsProgress(
            @NotNull List<@NotNull Requirement> requirements,
            @NotNull RequirementContext context
    ) {
        float progressSum = 0;
        int requirementsCount = 0;

        for (Requirement req : requirements) {
            if (req instanceof ActionRequirement actionRequirement) {
                progressSum += actionRequirement.getProgress(context);
                requirementsCount++;
            }
        }

        // Avoid division by zero
        if (requirementsCount == 0)
            return 1.0f;

        return progressSum / requirementsCount;
    }

    private static @NotNull TagResolver @NotNull [] getPlaceholdersOnRequirement(
            @NotNull Requirement requirement,
            @NotNull RequirementContext context
    ) {
        final List<TagResolver> resolvers = new ArrayList<>();

        if (requirement instanceof ActionRequirement actionRequirement) {
            resolvers.add(Placeholder.parsed("requirement_amount", actionRequirement.getCurrentValueString(context)));
            for (Object entry : actionRequirement.getPlaceholders().entrySet()) {
                final Map.Entry<String, String> mapEntry = (Map.Entry<String, String>) entry;
                resolvers.add(Placeholder.parsed(mapEntry.getKey(), mapEntry.getValue()));
            }
        }

        return resolvers.toArray(TagResolver[]::new);
    }
}
