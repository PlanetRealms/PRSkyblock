package com.planetrealms.skyblock.player.chat.cmd;

import com.planetrealms.commandapi.arguments.GreedyStringArgument;
import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.cmd.arg.OnlinePlayerNameArgument;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.entity.Player;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class MessageCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    public MessageCommand() {
        super("pm");
        this.withAliases("m", "message", "msg")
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
            player.sendMessage(ColorUtils.color(PRMessages.TYPE_ANOTHER_PLAYER.get()));
            return;
        }

        final PRPlayer PRPlayer = this.playerManager.getFromCache(player.getUniqueId());
        if (PRPlayer.getBlockedPlayers().contains(uuid)) {
            player.sendMessage(ColorUtils.color(PRMessages.CANNOT_MESSAGE_BLOCKED_PLAYER.get()));
            return;
        }

        INSTANCE.getPlayerChatManager().sendPrivateMessage(player, uuid, args.getUnchecked(1));
    }
}
