package gg.mylittleplanet.skyblock.player.chat.cmd;

import gg.mylittleplanet.commandapi.arguments.GreedyStringArgument;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.chat.PlayerChatManager;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.entity.Player;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class ReplyMessageCommand extends PaperUsageCommandTree {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    public ReplyMessageCommand() {
        super("reply");
        this.withAliases("r")
                .then(
                        new GreedyStringArgument("message")
                                .executesPlayer(this::onMessage)
                );
    }

    private void onMessage(Player player, CommandArguments args) {
        final MLPPlayer mlpPlayer = INSTANCE.getPlayerManager().getFromCache(player.getUniqueId());
        final UUID uuid = mlpPlayer.getLastMessageSender();
        if (uuid == null) {
            player.sendMessage(ColorUtils.color(MLPMessages.NO_PLAYER_TO_REPLY.get()));
            return;
        }

        final String targetName = this.playerManager.getPlayerNameById(uuid);
        // FIXME should log this case probably
        if (targetName == null) return;

        final String msg = args.getUnchecked(0);
        PlayerChatManager.sendPrivateMessage(player, uuid, msg);
    }
}
