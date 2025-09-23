package gg.mylittleplanet.skyblock.player.tp.cmd;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.OnlinePlayerNameArgument;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class TPACommand extends UsageCommandTree {
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    public TPACommand() {
        super("tpa");

        this.then(new OnlinePlayerNameArgument("player", true)
                .executesPlayer((sender, args) -> {
                    final UUID senderId = sender.getUniqueId();
                    final String targetName = args.getUnchecked(0);
                    final UUID targetId = playerManager.getPlayerIdByName(targetName);
                    if (teleportManager.hasTPRequest(targetId, senderId)) {
                        sender.sendMessage(ColorUtils.color(
                                MLPMessages.PLAYER_TPA_ALREADY_SENT.get(),
                                Placeholder.parsed("player", targetName)
                        ));
                        sounds.get("player-tpa-already-sent").play(sender);
                        return;
                    }

                    final RemotePlayerData target = playerManager.getRemotePlayerData(targetId);
                    if (!target.isTpaEnabled()) {
                        sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_TPA_TARGET_DISABLED.get()));
                        sounds.get("player-tpa-disabled").play(sender);
                        return;
                    }

                    if (!teleportManager.sendTPRequest(sender, targetId)) {
                        ErrorLog.unexpectedError(sender, "Could not send TPA request from " + sender.getName() + " to " + targetName + "!");
                        return;
                    }
                })
        );
    }
}
