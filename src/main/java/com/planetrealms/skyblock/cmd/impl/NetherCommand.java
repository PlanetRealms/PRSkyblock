package com.planetrealms.skyblock.cmd.impl;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.cmd.NavigationCommandAccess;
import com.planetrealms.skyblock.cmd.config.NavigationCommandConfig;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.tp.PlayerTeleportCountdownTask;
import com.planetrealms.skyblock.player.tp.PlayerTeleportManager;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.task.Task;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import java.util.Set;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class NetherCommand extends PaperUsageCommandTree {
    private final PRSounds sounds = INSTANCE.getSounds();
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    public NetherCommand() {
        super("nether");

        this.executesPlayer((sender, args) -> {
            if (!NavigationCommandAccess.check(sender, NavigationCommandConfig.NETHER_PERMISSION.get(),
                    NavigationCommandConfig.NETHER_SERVER_TYPES.get())) return;

            teleportManager.teleportWithCountdown(sender, new PlayerTeleportCountdownTask(
                    INSTANCE,
                    Set.of(sender),
                    4,
                    new int[]{4, 3, 2},
                    secs -> {
                        sounds.get("player-nether-tp-countdown").play(sender);
                        return ColorUtils.color(
                                PRMessages.PLAYER_NETHER_TP_COUNTDOWN.get(),
                                Placeholder.unparsed("time", String.valueOf(secs - 1))
                        );
                    },
                    completionReason -> {
                        if (completionReason == Task.CompletionReason.CANCELLED) {
                            sounds.get("player-nether-tp-countdown-cancelled").play(sender);
                            sender.sendMessage(ColorUtils.color(
                                    PRMessages.PLAYER_NETHER_TP_COUNTDOWN_CANCELLED.get()
                            ));
                            return;
                        }

                        sounds.get("player-nether-tp").play(sender);
                        sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_NETHER_TP.get()));
                        teleportManager.teleportToServerSpawn(sender, ProtocolServerType.NETHER);
                    }
            ));
        });
    }
}
