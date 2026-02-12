package gg.mylittleplanet.skyblock.player.tp.cmd;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.OnlinePlayerNameArgument;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.tp.PlayerTPRequestManager;
import gg.mylittleplanet.skyblock.player.tp.TPRequest;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import gg.mylittleplanet.toolkit.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class TPACommand extends PaperUsageCommandTree {
    private static final PlayerTPRequestManager TELEPORT_MANAGER = INSTANCE.getPlayerTPRequestManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();

    public TPACommand() {
        super("tpa");

        this.then(new OnlinePlayerNameArgument("player", true)
                .executesPlayer((sender, args) -> {
                    handleTPRequest(sender, args, TPRequest.Type.TP_AWAY);
                })
        );
    }

    public static void handleTPRequest(@NotNull Player sender, @NotNull CommandArguments args, @NotNull TPRequest.Type type) {
        final UUID senderId = sender.getUniqueId();
        final String targetName = args.getUnchecked(0);

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "cmd.tpa")) return;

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
            ErrorLog.unexpectedError(
                    DebugSourceImpl.PLAYER_TP,
                    sender,
                    "Could not send TPA request from " + sender.getName() + " to " + targetName + "!"
            );
            return;
        }

        final int cooldownMillis = PermissionUtils.getAmount(sender, "mlp.command.tpa.cooldown", 0);
        COOLDOWN_MANAGER.addActionCooldown(sender, "cmd.tpa", cooldownMillis);
    }
}
