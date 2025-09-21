package gg.mylittleplanet.skyblock.chat.cmd;

import gg.mylittleplanet.commandapi.arguments.GreedyStringArgument;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.chat.ChatManager;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.OnlinePlayerNameArgument;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import org.bukkit.entity.Player;

import java.util.UUID;

@MLPCommand
public class MessageCommand extends UsageCommandTree {

    private final ChatManager chatManager = MLPSkyblock.INSTANCE.getChatManager();
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    public MessageCommand() {
        super("pm");
        this.withAliases("msg", "m", "message")
                .thenNestedWithUsage(
                        new OnlinePlayerNameArgument("player", true),
                        new GreedyStringArgument("message")
                                .executesPlayer(this::onMessage)
                );
    }

    private void onMessage(Player player, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
        if (uuid == null) return;

        if (uuid.equals(player.getUniqueId())) {
            player.sendMessage(ColorUtils.color(MLPMessages.TYPE_ANOTHER_PLAYER.get()));
            return;
        }

        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        if (mlpPlayer.getBlockedPlayers().contains(uuid)) {
            player.sendMessage(ColorUtils.color(MLPMessages.CANNOT_MESSAGE_BLOCKED_PLAYER.get()));
            return;
        }

        this.chatManager.sendPrivateMessage(player, uuid, targetName, args.getUnchecked(1));
    }
}
