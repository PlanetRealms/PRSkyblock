package gg.mylittleplanet.skyblock.requirement;

import gg.mylittleplanet.commons.utils.ColorUtils;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@UtilityClass
public class RequirementUtils {

    public static @NotNull List<@NotNull TagResolver> parseRequirementPlaceholders(
            @NotNull List<@NotNull Requirement> requirements,
            @NotNull RequirementContext context
    ) {
        final List<TagResolver> resolvers = new ArrayList<>();

        for (int i = 0; i < requirements.size(); i++) {
            resolvers.add(Placeholder.component(
                    "requirement_" + (i + 1),
                    requirements.get(i).isMet(context)
                            ? ColorUtils.color(requirements.get(i).getMetDescription())
                            : ColorUtils.color(requirements.get(i).getNotMetDescription())
            ));
        }

        return resolvers;
    }
}
