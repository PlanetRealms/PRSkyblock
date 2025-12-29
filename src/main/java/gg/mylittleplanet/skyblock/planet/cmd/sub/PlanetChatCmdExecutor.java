package gg.mylittleplanet.skyblock.planet.cmd.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetChatCmdExecutor extends PlanetCommandExecutor {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(sender.getUniqueId());

        mlpPlayer.setTeamChatEnabled(!mlpPlayer.isTeamChatEnabled());

        sender.sendMessage(ColorUtils.color(
                mlpPlayer.isTeamChatEnabled() ?
                        MLPMessages.TEAM_CHAT_ENABLED.get() :
                        MLPMessages.TEAM_CHAT_DISABLED.get()
                )
        );
    }
}
