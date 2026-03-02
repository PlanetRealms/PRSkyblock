package gg.mylittleplanet.skyblock.cmd.custom;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import gg.mylittleplanet.skyblock.requirement.player.PlayerRequirementContext;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class CustomCommand extends CommandAPICommand {
    private final @NotNull CustomCommandData customCommandData;

    public CustomCommand(@NotNull CustomCommandData customCommandData) {
        super(customCommandData.commandName());
        this.customCommandData = customCommandData;
        this.executesPlayer(this::onExecute);
    }

    private void onExecute(Player player, CommandArguments args) {
        if (INSTANCE.getPlayerActionCooldownManager().addAndHandleActionCooldown(
            player,
            "custom-command-" + this.customCommandData.commandName(),
            this.customCommandData.cooldown()
        ))
            return;
            
        final MLPPlayer mlpPlayer = INSTANCE.getPlayerManager().getFromCache(player.getUniqueId());
        final PlayerRequirementContext context = new PlayerRequirementContext(mlpPlayer);

        final List<ActionRequirement> failedRequirements = this.customCommandData.requirements().stream()
                .filter(requirement -> !requirement.isMet(context))
                .toList();

        final PlayerActionContext actionContext = new PlayerActionContext(mlpPlayer);
        if (!failedRequirements.isEmpty()) {
            failedRequirements.forEach(actionRequirement ->
                    INSTANCE.getCustomActionManager().runAction(
                            actionContext,
                            actionRequirement.getParsedNotMetActions(),
                            new HashMap<>()
                    )
            );
            return;
        }

        INSTANCE.getCustomActionManager().runAction(
                new PlayerActionContext(mlpPlayer),
                this.customCommandData.actions(),
                new HashMap<>()
        );
    }
}
