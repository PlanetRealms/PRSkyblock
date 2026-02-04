package gg.mylittleplanet.skyblock.player.chat.cmd;

import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.chat.cmd.arg.SpyingPlayerNameArgument;
import gg.mylittleplanet.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class SocialSpyCommand extends PaperUsageCommandTree {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    public SocialSpyCommand() {
        super("socialspy");
        this.withPermission("mlp.admin.command.socialspy")
                .thenNestedWithUsage(
                        new LiteralArgument("add"),
                        new KnownPlayerNameArgument("player", true)
                                .executesPlayer(this::onAdd)
                )
                .then(
                        new LiteralArgument("list")
                                .executesPlayer(this::onList)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("remove"),
                        new SpyingPlayerNameArgument("player")
                                .executesPlayer(this::onRemove)
                )
                .then(
                        new LiteralArgument("clear")
                                .executesPlayer(this::onClear)
                );
    }

    private void onClear(Player player, CommandArguments args) {
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        mlpPlayer.getSpyingPlayers().clear();

        player.sendMessage(ColorUtils.color(MLPMessages.CLEARED_SPYING_PLAYERS.get()));
    }

    private void onRemove(Player player, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
        if (uuid == null) return;

        if (uuid.equals(player.getUniqueId())) {
            player.sendMessage(ColorUtils.color(MLPMessages.TYPE_ANOTHER_PLAYER.get()));
            return;
        }

        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        player.sendMessage(ColorUtils.color(
                MLPMessages.SOCIAL_SPY_DISABLED.get(),
                Placeholder.parsed("player", targetName)
        ));
        mlpPlayer.removeBlockedPlayer(uuid);
    }

    private void onList(Player player, CommandArguments args) {
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        final Set<UUID> spyingPlayers = mlpPlayer.getSpyingPlayers();
        if (spyingPlayers.isEmpty()) {
            player.sendMessage(ColorUtils.color(
                    MLPMessages.EMPTY_SPYING_LIST.get()
            ));
            return;
        }

        player.sendMessage(ColorUtils.color(
                MLPMessages.PLAYER_SPY_LIST.get(),
                Placeholder.parsed("players", mlpPlayer.getBlockedPlayers().stream()
                        .map(this.playerManager::getPlayerNameByIdSafe)
                        .collect(Collectors.joining(", "))
                )
        ));
    }

    private void onAdd(Player player, CommandArguments args) {
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        final String playerName = args.getUnchecked(0);
        final UUID playerId = this.playerManager.getPlayerIdByName(playerName);
        if (playerId == null) return;

        final boolean added = mlpPlayer.getSpyingPlayers().add(playerId);
        if (!added) {
            player.sendMessage(ColorUtils.color(MLPMessages.ALREADY_SPYING_PLAYER.get()));
            return;
        }

        player.sendMessage(ColorUtils.color(
                MLPMessages.SOCIAL_SPY_ENABLED.get(),
                Placeholder.parsed("player", playerName)
        ));
    }
}
