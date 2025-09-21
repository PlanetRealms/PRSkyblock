package gg.mylittleplanet.skyblock.chat.cmd;

import gg.mylittleplanet.commandapi.arguments.GreedyStringArgument;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.chat.ChatManager;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import org.bukkit.entity.Player;

import java.util.UUID;

@MLPCommand
public class ReplyMessageCommand extends UsageCommandTree {
    private final ChatManager chatManager = MLPSkyblock.INSTANCE.getChatManager();
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    public ReplyMessageCommand() {
        super("reply");
        this.withAliases("r")
                .then(
                        new GreedyStringArgument("message")
                                .executesPlayer(this::onMessage)
                );
    }

    private void onMessage(Player player, CommandArguments args) {
        final UUID uuid = this.chatManager.get(player.getUniqueId());
        if (uuid == null) {
            player.sendMessage(ColorUtils.color(MLPMessages.NO_PLAYER_TO_REPLY.get()));
            return;
        }

        final String targetName = this.playerManager.getPlayerNameById(uuid);
        if (targetName == null) return;

        final String msg = args.getUnchecked(0);
        this.chatManager.sendPrivateMessage(player, uuid, targetName, msg);
    }
}
