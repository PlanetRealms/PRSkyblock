package com.planetrealms.skyblock.player.chat.cmd;

import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class BlocklistCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    public BlocklistCommand() {
        super("blocklist");
        this.executesPlayer(this::onBlocklist)
                .then(new LiteralArgument("clear")
                        .executesPlayer(this::onClear)
                );
    }

    private void onClear(Player player, CommandArguments args) {
        final PRPlayer PRPlayer = this.playerManager.getFromCache(player.getUniqueId());
        PRPlayer.getBlockedPlayers().clear();

        player.sendMessage(ColorUtils.color(PRMessages.PLAYER_BLOCK_LIST_CLEARED.get()));
    }

    private void onBlocklist(Player player, CommandArguments args) {
        final PRPlayer PRPlayer = this.playerManager.getFromCache(player.getUniqueId());
        final Set<UUID> blockedPlayers = PRPlayer.getBlockedPlayers();
        if (blockedPlayers.isEmpty()) {
            player.sendMessage(ColorUtils.color(
                    PRMessages.NO_BLOCKED_PLAYERS.get()
            ));
            return;
        }

        player.sendMessage(ColorUtils.color(
                PRMessages.PLAYER_BLOCK_LIST.get(),
                Placeholder.parsed("players", PRPlayer.getBlockedPlayers().stream()
                        .map(this.playerManager::getPlayerNameByIdSafe)
                        .collect(Collectors.joining(", "))
                )
        ));
    }
}
