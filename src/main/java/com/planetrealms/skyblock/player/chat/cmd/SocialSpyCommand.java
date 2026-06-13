package com.planetrealms.skyblock.player.chat.cmd;

import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.chat.cmd.arg.SpyingPlayerNameArgument;
import com.planetrealms.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class SocialSpyCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    public SocialSpyCommand() {
        super("socialspy");
        this.withPermission("pr.admin.command.socialspy")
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
        final PRPlayer PRPlayer = this.playerManager.getFromCache(player.getUniqueId());
        PRPlayer.getSpyingPlayers().clear();

        player.sendMessage(ColorUtils.color(PRMessages.CLEARED_SPYING_PLAYERS.get()));
    }

    private void onRemove(Player player, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
        if (uuid == null) return;

        if (uuid.equals(player.getUniqueId())) {
            player.sendMessage(ColorUtils.color(PRMessages.TYPE_ANOTHER_PLAYER.get()));
            return;
        }

        final PRPlayer PRPlayer = this.playerManager.getFromCache(player.getUniqueId());
        player.sendMessage(ColorUtils.color(
                PRMessages.SOCIAL_SPY_DISABLED.get(),
                Placeholder.parsed("player", targetName)
        ));
        PRPlayer.removeBlockedPlayer(uuid);
    }

    private void onList(Player player, CommandArguments args) {
        final PRPlayer PRPlayer = this.playerManager.getFromCache(player.getUniqueId());
        final Set<UUID> spyingPlayers = PRPlayer.getSpyingPlayers();
        if (spyingPlayers.isEmpty()) {
            player.sendMessage(ColorUtils.color(
                    PRMessages.EMPTY_SPYING_LIST.get()
            ));
            return;
        }

        player.sendMessage(ColorUtils.color(
                PRMessages.PLAYER_SPY_LIST.get(),
                Placeholder.parsed("players", PRPlayer.getBlockedPlayers().stream()
                        .map(this.playerManager::getPlayerNameByIdSafe)
                        .collect(Collectors.joining(", "))
                )
        ));
    }

    private void onAdd(Player player, CommandArguments args) {
        final PRPlayer PRPlayer = this.playerManager.getFromCache(player.getUniqueId());
        final String playerName = args.getUnchecked(0);
        final UUID playerId = this.playerManager.getPlayerIdByName(playerName);
        if (playerId == null) return;

        final boolean added = PRPlayer.getSpyingPlayers().add(playerId);
        if (!added) {
            player.sendMessage(ColorUtils.color(PRMessages.ALREADY_SPYING_PLAYER.get()));
            return;
        }

        player.sendMessage(ColorUtils.color(
                PRMessages.SOCIAL_SPY_ENABLED.get(),
                Placeholder.parsed("player", playerName)
        ));
    }
}
