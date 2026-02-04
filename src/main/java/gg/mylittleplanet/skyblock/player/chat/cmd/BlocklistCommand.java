package gg.mylittleplanet.skyblock.player.chat.cmd;

import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class BlocklistCommand extends PaperUsageCommandTree {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    public BlocklistCommand() {
        super("blocklist");
        this.executesPlayer(this::onBlocklist)
                .then(new LiteralArgument("clear")
                        .executesPlayer(this::onClear)
                );
    }

    private void onClear(Player player, CommandArguments args) {
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        mlpPlayer.getBlockedPlayers().clear();

        player.sendMessage(ColorUtils.color(MLPMessages.PLAYER_BLOCK_LIST_CLEARED.get()));
    }

    private void onBlocklist(Player player, CommandArguments args) {
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        final Set<UUID> blockedPlayers = mlpPlayer.getBlockedPlayers();
        if (blockedPlayers.isEmpty()) {
            player.sendMessage(ColorUtils.color(
                    MLPMessages.NO_BLOCKED_PLAYERS.get()
            ));
            return;
        }

        player.sendMessage(ColorUtils.color(
                MLPMessages.PLAYER_BLOCK_LIST.get(),
                Placeholder.parsed("players", mlpPlayer.getBlockedPlayers().stream()
                        .map(this.playerManager::getPlayerNameByIdSafe)
                        .collect(Collectors.joining(", "))
                )
        ));
    }
}
