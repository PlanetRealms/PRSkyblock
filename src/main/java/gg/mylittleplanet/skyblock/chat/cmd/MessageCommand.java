package gg.mylittleplanet.skyblock.chat.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.GreedyStringArgument;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.chat.ChatManager;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.OnlinePlayerNameArgument;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import org.bukkit.entity.Player;

import java.util.UUID;

@MLPCommand
public class MessageCommand extends CommandAPICommand {

    private final ChatManager chatManager = MLPSkyblock.INSTANCE.getChatManager();
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    public MessageCommand() {
        super("pm");
        this.withArguments(
                        new OnlinePlayerNameArgument("player", true),
                        new GreedyStringArgument("message")
                )
                .executesPlayer(this::onMessage);
    }

    private void onMessage(Player player, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
        if (uuid == null) return;

        if (uuid.equals(player.getUniqueId())) {
            player.sendMessage(ColorUtils.color(MLPMessages.TYPE_ANOTHER_PLAYER.getValue()));
            return;
        }

        this.chatManager.sendPrivateMessage(player, uuid, targetName, args.getUnchecked(1));
    }
}
