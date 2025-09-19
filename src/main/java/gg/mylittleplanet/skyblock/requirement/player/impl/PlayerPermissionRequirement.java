package gg.mylittleplanet.skyblock.requirement.player.impl;

import gg.mylittleplanet.skyblock.requirement.player.PlayerRequirement;
import gg.mylittleplanet.skyblock.requirement.player.PlayerRequirementContext;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Getter
public class PlayerPermissionRequirement extends PlayerRequirement {
    private final @NotNull String permission;
    private final boolean status;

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
}
