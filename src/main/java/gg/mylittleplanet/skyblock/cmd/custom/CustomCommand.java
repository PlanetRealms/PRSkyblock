package gg.mylittleplanet.skyblock.cmd.custom;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class CustomCommand extends CommandAPICommand {

    private final @NotNull CustomCommandData customCommandData;
    public CustomCommand(@NotNull CustomCommandData customCommandData) {
        super(customCommandData.commandName());
        this.customCommandData = customCommandData;
        this.executesPlayer(this::onExecute);
    }

    private void onExecute(Player player, CommandArguments args) {
        final MLPPlayer mlpPlayer = INSTANCE.getPlayerManager().getFromCache(player.getUniqueId());

        INSTANCE.getCustomActionManager().runAction(
                new PlayerActionContext(mlpPlayer),
                this.customCommandData.actions(),
                new HashMap<>()
        );
    }
}
