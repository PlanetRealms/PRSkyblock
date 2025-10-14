package gg.mylittleplanet.skyblock.requirement.defaults.impl;

import gg.mylittleplanet.skyblock.requirement.player.PlayerRequirement;
import gg.mylittleplanet.skyblock.requirement.player.PlayerRequirementContext;
import lombok.Getter;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

/**
 * A requirement that always returns the same result regardless of context.
 * Useful for conditional logic or as placeholders in requirement chains.
 */
@Getter
public class ConstantRequirement extends PlayerRequirement<Boolean> {
    private boolean result;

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

    @Override
    public float getProgress(@NotNull PlayerRequirementContext object) {
        return result ? 1.0f : 0.0f;
    }

    @Override
    public @Nullable Boolean getCurrentValue(@NotNull PlayerRequirementContext object) {
        return result;
    }

    @Override
    public @NotNull String getCurrentValueString(@NotNull PlayerRequirementContext object) {
        return String.valueOf(result);
    }

    @Override
    public @NotNull List<@NotNull TagResolver> getTagResolvers() {
        return List.of(
                Placeholder.parsed("result", this.result + "")
        );
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull Object> getTemplateMap() {
        return Map.of(
                "result", this.result
        );
    }

    @Override
    public void setTemplateValue(@NotNull String key, @NotNull Object value) {
        if (key.equals("result"))
            this.result = (boolean) value;
    }
}
