package com.planetrealms.skyblock.cmd.custom;

import com.planetrealms.commandapi.CommandAPICommand;
import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.actions.context.PlayerActionContext;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.requirement.ActionRequirement;
import com.planetrealms.skyblock.requirement.player.PlayerRequirementContext;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class CustomCommand extends CommandAPICommand {
    private final @NotNull CustomCommandData customCommandData;

    public CustomCommand(@NotNull CustomCommandData customCommandData) {
        super(customCommandData.commandName());
        this.customCommandData = customCommandData;

        this.withAliases(customCommandData.aliases().toArray(String[]::new));
        this.executesPlayer(this::onExecute);
    }

    private void onExecute(Player player, CommandArguments args) {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.CUSTOM_COMMAND,
                String.format("Player %s executed custom command %s", player.getName(), this.customCommandData.commandName())
        );
        if (!INSTANCE.getPlayerActionCooldownManager().addAndHandleActionCooldown(
                player,
                "custom-command-" + this.customCommandData.commandName(),
                this.customCommandData.cooldown()
        )) {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.CUSTOM_COMMAND,
                    String.format("Player %s is on cooldown for custom command %s", player.getName(), this.customCommandData.commandName())
            );
            return;
        }

        DEBUG_LOGGER.debug(
                DebugSourceImpl.CUSTOM_COMMAND,
                String.format("Player %s is not on cooldown for custom command %s", player.getName(), this.customCommandData.commandName())
        );

        final PRPlayer prPlayer = INSTANCE.getPlayerManager().getFromCache(player.getUniqueId());
        final PlayerRequirementContext context = new PlayerRequirementContext(prPlayer);

        final List<ActionRequirement> failedRequirements = this.customCommandData.requirements().stream()
                .filter(requirement -> !requirement.isMet(context))
                .toList();

        final PlayerActionContext actionContext = new PlayerActionContext(prPlayer);
        if (!failedRequirements.isEmpty()) {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.CUSTOM_COMMAND,
                    String.format(
                            "Player %s failed requirements for custom command %s: %s", 
                            player.getName(), 
                            this.customCommandData.commandName(),
                            failedRequirements
                    )
            );
            failedRequirements.forEach(actionRequirement ->
                    INSTANCE.getCustomActionManager().runActionAsync(
                            actionContext,
                            actionRequirement.getParsedNotMetActions(),
                            new HashMap<>(),
                            false
                    )
            );
            return;
        }

        DEBUG_LOGGER.debug(
                DebugSourceImpl.CUSTOM_COMMAND,
                String.format("Player %s met all requirements for custom command %s", player.getName(), this.customCommandData.commandName())
        );

        INSTANCE.getCustomActionManager().runActionAsync(
                new PlayerActionContext(prPlayer),
                this.customCommandData.actions(),
                new HashMap<>(),
                false
        );

        DEBUG_LOGGER.debug(
                DebugSourceImpl.CUSTOM_COMMAND,
                String.format("Player %s executed custom command %s successfully", player.getName(), this.customCommandData.commandName())
        );
    }
}
