package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.server.ProtocolServerType;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportCountdownTask;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import gg.mylittleplanet.toolkit.task.Task;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import java.util.Set;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class NetherCommand extends PaperUsageCommandTree {
    private final MLPSounds sounds = INSTANCE.getSounds();
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    public NetherCommand() {
        super("nether");

        this.executesPlayer((sender, args) -> {

            teleportManager.teleportWithCountdown(sender, new PlayerTeleportCountdownTask(
                    INSTANCE,
                    Set.of(sender),
                    4,
                    new int[]{4, 3, 2},
                    secs -> {
                        sounds.get("player-nether-tp-countdown").play(sender);
                        return ColorUtils.color(
                                MLPMessages.PLAYER_NETHER_TP_COUNTDOWN.get(),
                                Placeholder.unparsed("time", String.valueOf(secs - 1))
                        );
                    },
                    completionReason -> {
                        if (completionReason == Task.CompletionReason.CANCELLED) {
                            sounds.get("player-nether-tp-countdown-cancelled").play(sender);
                            sender.sendMessage(ColorUtils.color(
                                    MLPMessages.PLAYER_NETHER_TP_COUNTDOWN_CANCELLED.get()
                            ));
                            return;
                        }

                        sounds.get("player-nether-tp").play(sender);
                        sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_NETHER_TP.get()));
                        teleportManager.teleportToServerSpawn(sender, ProtocolServerType.NETHER);
                    }
            ));
        });
    }
}
