package gg.mylittleplanet.skyblock.player.chat.cmd;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.chat.cmd.arg.BlockedPlayerNameArgument;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class UnblockCommand extends PaperUsageCommandTree {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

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
            player.sendMessage(ColorUtils.color(MLPMessages.TYPE_ANOTHER_PLAYER.get()));
            return;
        }

        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        if (!mlpPlayer.getBlockedPlayers().contains(uuid)) {
            player.sendMessage(ColorUtils.color(MLPMessages.PLAYER_NOT_BLOCKED.get()));
            return;
        }

        player.sendMessage(ColorUtils.color(
                MLPMessages.PLAYER_UNBLOCKED.get(),
                Placeholder.parsed("player", targetName)
        ));
        mlpPlayer.removeBlockedPlayer(uuid);
    }
}
