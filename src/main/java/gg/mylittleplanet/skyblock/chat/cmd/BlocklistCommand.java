package gg.mylittleplanet.skyblock.chat.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.stream.Collectors;

@MLPCommand
public class BlocklistCommand extends CommandAPICommand {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    public BlocklistCommand() {
        super("blocklist");
        this.executesPlayer(this::onBlocklist)
                .withSubcommand(new CommandAPICommand("clear")
                        .executesPlayer(this::onClear));
    }

    private void onClear(Player player, CommandArguments args) {
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        mlpPlayer.getBlockedPlayers().clear();

        player.sendMessage(ColorUtils.color(MLPMessages.PLAYER_BLOCK_LIST_CLEARED.getValue()));
    }

    private void onBlocklist(Player player, CommandArguments args) {
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        player.sendMessage(ColorUtils.color(
                MLPMessages.PLAYER_BLOCK_LIST.getValue(),
                Placeholder.parsed("players", mlpPlayer.getBlockedPlayers().stream()
                        .map(this::getName)
                        .collect(Collectors.joining(", "))
                )
        ));
    }

    private @NotNull String getName(@NotNull UUID uuid) {
        final String name = this.playerManager.getPlayerNameById(uuid);
        return name == null ? "N/A" : name;
    }
}
