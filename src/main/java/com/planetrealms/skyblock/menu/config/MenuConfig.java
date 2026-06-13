package com.planetrealms.skyblock.menu.config;

import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.requirement.ActionRequirement;
import com.planetrealms.skyblock.requirement.player.PlayerRequirementContext;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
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

        public boolean canView(@NotNull PRPlayer PRPlayer) {
            final PlayerRequirementContext context = new PlayerRequirementContext(PRPlayer);

            return this.viewRequirements.stream()
                    .allMatch(requirement -> requirement.isMet(context));
        }
    }

    public record MenuActionData(@NotNull List<@NotNull ClickType> clickTypes,
                                 @NotNull List<@NotNull ActionRequirement> requirements,
                                 @NotNull List<@NotNull String> actions) {}
}
