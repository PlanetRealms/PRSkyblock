package gg.mylittleplanet.skyblock.menu.config;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import gg.mylittleplanet.skyblock.requirement.player.PlayerRequirementContext;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.bukkit.event.inventory.ClickType;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Set;

public record MenuConfig(
        @NotNull String title,
        @NotNull String @NotNull[] pattern,
        @NotNull Map<@NotNull Character, @NotNull ConfigItemBuilder> buttonMappings,
        @NotNull List<@NotNull MenuItem> items
) {

    public record MenuItem(
            int priority,
            int slot,
            @NotNull ConfigItemBuilder itemBuilder,
            @NotNull List<@NotNull ActionRequirement> viewRequirements,
            @NotNull List<@NotNull ActionRequirement> globalRequirements,
            @NotNull Set<@NotNull MenuActionData> actions
    ) {

        public boolean canView(@NotNull MLPPlayer mlpPlayer) {
            final PlayerRequirementContext context = new PlayerRequirementContext(mlpPlayer);

            return this.viewRequirements.stream()
                    .allMatch(requirement -> requirement.isMet(context));
        }
    }

    public record MenuActionData(@NotNull List<@NotNull ClickType> clickTypes,
                                 @NotNull List<@NotNull ActionRequirement> requirements,
                                 @NotNull List<@NotNull String> actions) {}
}
