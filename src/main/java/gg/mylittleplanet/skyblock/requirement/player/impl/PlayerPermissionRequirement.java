package gg.mylittleplanet.skyblock.requirement.player.impl;

import gg.mylittleplanet.skyblock.requirement.player.PlayerRequirement;
import gg.mylittleplanet.skyblock.requirement.player.PlayerRequirementContext;
import lombok.Getter;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

@Getter
public class PlayerPermissionRequirement extends PlayerRequirement<Boolean> {
    private @NotNull String permission;
    private boolean status;

    public PlayerPermissionRequirement(@NotNull String metDescription,
                                       @NotNull String notMetDescription,
                                       @NotNull List<@NotNull String> notMetActions,
                                       @NotNull String permission,
                                       boolean status
    ) {
        super(metDescription, notMetDescription, notMetActions);
        this.permission = permission;
        this.status = status;
    }

    @Override
    public boolean isMet(@NotNull PlayerRequirementContext context) {
        final boolean hasPermission = context.getPlayer().getOnlinePlayer().hasPermission(this.permission);
        return this.status == hasPermission;
    }

    @Override
    public float getProgress(@NotNull PlayerRequirementContext object) {
        final boolean hasPermission = object.getPlayer().getOnlinePlayer().hasPermission(this.permission);
        return this.status == hasPermission ? 1.0f : 0.0f;
    }

    @Override
    public @Nullable Boolean getCurrentValue(@NotNull PlayerRequirementContext object) {
        return object.getPlayer().getOnlinePlayer().hasPermission(this.permission);
    }

    @Override
    public @NotNull String getCurrentValueString(@NotNull PlayerRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object));
    }

    @Override
    public @NotNull List<@NotNull TagResolver> getTagResolvers() {
        return List.of(
                Placeholder.parsed("permission", this.permission),
                Placeholder.parsed("status", this.status + "")
        );
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull Object> getTemplateMap() {
        return Map.of(
                "permission", this.permission,
                "status", this.status
        );
    }

    @Override
    public void setTemplateValue(@NotNull String key, @NotNull Object value) {
        switch (key) {
            case "permission" -> this.permission = (String) value;
            case "status" -> this.status = (boolean) value;
        }
    }
}
