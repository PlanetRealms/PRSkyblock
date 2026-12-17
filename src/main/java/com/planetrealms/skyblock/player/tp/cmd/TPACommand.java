package com.planetrealms.skyblock.player.tp.cmd;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.cmd.arg.OnlinePlayerNameArgument;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.skyblock.player.tp.PlayerTPRequestManager;
import com.planetrealms.skyblock.player.tp.TPRequest;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class TPACommand extends PaperUsageCommandTree {
    private static final PlayerTPRequestManager TELEPORT_MANAGER = INSTANCE.getPlayerTPRequestManager();
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();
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
            sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_TPA_SELF.get()));
            SOUNDS.get("player-tpa-self").play(sender);
            return;
        }

        final UUID targetId = PLAYER_MANAGER.getPlayerIdByName(targetName);
        if (TELEPORT_MANAGER.hasTPRequest(targetId, senderId, null)) {
            sender.sendMessage(ColorUtils.color(
                    PRMessages.PLAYER_TPA_ALREADY_SENT.get(),
                    Placeholder.parsed("player", targetName)
            ));
            SOUNDS.get("player-tpa-already-sent").play(sender);
            return;
        }

        final RemotePlayerData target = PLAYER_MANAGER.getRemotePlayerData(targetId);
        if (!target.isTpaEnabled()) {
            sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_TPA_TARGET_DISABLED.get()));
            SOUNDS.get("player-tpa-disabled").play(sender);
            return;
        }

        if (!TELEPORT_MANAGER.sendTPRequest(sender, targetId, type)) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_TP,
                    sender,
                    "Could not send TPA request from " + sender.getName() + " to " + targetName + "!"
            );
            return;
        }

        final int cooldownMillis = PermissionUtils.getMinAmount(sender, "pr.command.tpa.cooldown", 0);
        COOLDOWN_MANAGER.addActionCooldown(sender, "cmd.tpa", cooldownMillis);
    }
}
