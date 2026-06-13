package com.planetrealms.skyblock.player.chat.cmd;

import com.planetrealms.commandapi.arguments.GreedyStringArgument;
import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.DebugSourceImpl;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.entity.Player;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class ReplyMessageCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    public ReplyMessageCommand() {
        super("reply");
        this.withAliases("r")
                .then(
                        new GreedyStringArgument("message")
                                .executesPlayer(this::onMessage)
                );
    }

    private void onMessage(Player player, CommandArguments args) {
        final PRPlayer PRPlayer = INSTANCE.getPlayerManager().getFromCache(player.getUniqueId());
        final UUID uuid = PRPlayer.getLastMessageSender();
        if (uuid == null) {
            player.sendMessage(ColorUtils.color(PRMessages.NO_PLAYER_TO_REPLY.get()));
            return;
        }

        final String targetName = this.playerManager.getPlayerNameById(uuid);
        if (targetName == null) {
            DEBUG_LOGGER.warn(
                    DebugSourceImpl.PLAYER_CHAT,
                    "Unable to find player name for ID " + uuid + " when trying to reply to a player."
            );
            return;
        }

        final String msg = args.getUnchecked(0);
        INSTANCE.getPlayerChatManager().sendPrivateMessage(player, uuid, msg);
    }
}
