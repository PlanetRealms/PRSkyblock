package gg.mylittleplanet.skyblock.chat.cmd;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.UUID;

@MLPCommand
public class UnblockCommand extends UsageCommandTree {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    public UnblockCommand() {
        super("unblock");
        this.withAliases("unignore")
                .then(
                        // FIXME make custom arg and then you don't have to check for non blocked players
                        new KnownPlayerNameArgument("player", true)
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
        mlpPlayer.getBlockedPlayers().remove(uuid);
    }
}
