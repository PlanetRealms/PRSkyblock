package com.planetrealms.skyblock.player.chat.cmd;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class BlockCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    public BlockCommand() {
        super("block");
        this.withAliases("ignore")
                .then(new KnownPlayerNameArgument("player", true)
                        .executesPlayer(this::onBlock)
                );
    }

    private void onBlock(Player player, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
        if (uuid == null) return;

        if (uuid.equals(player.getUniqueId())) {
            player.sendMessage(ColorUtils.color(PRMessages.TYPE_ANOTHER_PLAYER.get()));
            return;
        }

        final PRPlayer prPlayer = this.playerManager.getFromCache(player.getUniqueId());
        if (prPlayer.getBlockedPlayers().contains(uuid)) {
            player.sendMessage(ColorUtils.color(PRMessages.PLAYER_ALREADY_BLOCKED.get()));
            return;
        }

        player.sendMessage(ColorUtils.color(
                PRMessages.PLAYER_BLOCKED.get(),
                Placeholder.parsed("player", targetName)
        ));
        prPlayer.addBlockedPlayer(uuid);
    }
}
