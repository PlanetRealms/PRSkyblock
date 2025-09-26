package gg.mylittleplanet.skyblock.player.tp.cmd;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.OnlinePlayerNameArgument;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.skyblock.player.tp.TPRequest;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class TPACommand extends UsageCommandTree {
    private static final PlayerTeleportManager TELEPORT_MANAGER = INSTANCE.getPlayerTeleportManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();

    public TPACommand() {
        super("tpa");

        this.then(new OnlinePlayerNameArgument("player", true)
                .executesPlayer((sender, args) -> {
                    System.out.println("REQUESTS BEFORE = " + TELEPORT_MANAGER.getPendingRequests());
                    handleTPRequest(sender, args, TPRequest.Type.TP_AWAY);
                    System.out.println("REQUESTS AFTER = " + TELEPORT_MANAGER.getPendingRequests());
                })
        );
    }

    public static void handleTPRequest(@NotNull Player sender, @NotNull CommandArguments args, @NotNull TPRequest.Type type) {
        final UUID senderId = sender.getUniqueId();
        final String targetName = args.getUnchecked(0);

        if (targetName.equals(sender.getName())) {
            sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_TPA_SELF.get()));
            SOUNDS.get("player-tpa-self").play(sender);
            return;
        }

        final UUID targetId = PLAYER_MANAGER.getPlayerIdByName(targetName);
        if (TELEPORT_MANAGER.hasTPRequest(targetId, senderId, null)) {
            sender.sendMessage(ColorUtils.color(
                    MLPMessages.PLAYER_TPA_ALREADY_SENT.get(),
                    Placeholder.parsed("player", targetName)
            ));
            SOUNDS.get("player-tpa-already-sent").play(sender);
            return;
        }

        final RemotePlayerData target = PLAYER_MANAGER.getRemotePlayerData(targetId);
        if (!target.isTpaEnabled()) {
            sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_TPA_TARGET_DISABLED.get()));
            SOUNDS.get("player-tpa-disabled").play(sender);
            return;
        }

        if (!TELEPORT_MANAGER.sendTPRequest(sender, targetId, type)) {
            ErrorLog.unexpectedError(sender, "Could not send TPA request from " + sender.getName() + " to " + targetName + "!");
            return;
        }
    }
}
