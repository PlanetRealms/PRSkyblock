package com.planetrealms.skyblock.player.chat.cmd;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.chat.cmd.arg.BlockedPlayerNameArgument;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class UnblockCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    public UnblockCommand() {
        super("unblock");
        this.withAliases("unignore")
                .then(
                        new BlockedPlayerNameArgument("player")
                                .executesPlayer(this::onUnblock)
                );
    }

    private void onUnblock(Player player, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
        if (uuid == null) return;

        if (uuid.equals(player.getUniqueId())) {
            player.sendMessage(ColorUtils.color(PRMessages.TYPE_ANOTHER_PLAYER.get()));
            return;
        }

        final PRPlayer prPlayer = this.playerManager.getFromCache(player.getUniqueId());
        if (!prPlayer.getBlockedPlayers().contains(uuid)) {
            player.sendMessage(ColorUtils.color(PRMessages.PLAYER_NOT_BLOCKED.get()));
            return;
        }

        player.sendMessage(ColorUtils.color(
                PRMessages.PLAYER_UNBLOCKED.get(),
                Placeholder.parsed("player", targetName)
        ));
        prPlayer.removeBlockedPlayer(uuid);
    }
}
