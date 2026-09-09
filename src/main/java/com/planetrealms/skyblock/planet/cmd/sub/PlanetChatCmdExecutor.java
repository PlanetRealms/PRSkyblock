package com.planetrealms.skyblock.planet.cmd.sub;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlanetChatCmdExecutor extends PlanetCommandExecutor {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final PRPlayer prPlayer = this.playerManager.getFromCache(sender.getUniqueId());

        prPlayer.setTeamChatEnabled(!prPlayer.isTeamChatEnabled());

        sender.sendMessage(ColorUtils.color(
                prPlayer.isTeamChatEnabled() ?
                        PRMessages.TEAM_CHAT_ENABLED.get() :
                        PRMessages.TEAM_CHAT_DISABLED.get()
                )
        );
    }
}
