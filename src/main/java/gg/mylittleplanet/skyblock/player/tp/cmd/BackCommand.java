package gg.mylittleplanet.skyblock.player.tp.cmd;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.logger.DebugSource;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.config.PlayerConfig;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportCountdownTask;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import gg.mylittleplanet.toolkit.task.Task;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import java.util.Set;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class BackCommand extends UsageCommandTree {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final MLPSounds sounds = INSTANCE.getSounds();
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    public BackCommand() {
        super("back");

        this.executesPlayer((sender, args) -> {
            final MLPPlayer player = playerManager.getFromCache(sender.getUniqueId());

            final long expiryMillis = PlayerConfig.BACK_CMD_EXPIRY_MILLIS.get();
            if (player.getLastDeathData() == null
                    || (player.getLastDeathData().deathTime() + expiryMillis < System.currentTimeMillis())) {
                sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_BACK_NO_LOCATION.get()));
                sounds.get("player-back-no-location").play(sender);
                return;
            }

            teleportManager.teleportWithCountdown(sender, new PlayerTeleportCountdownTask(
                    INSTANCE,
                    Set.of(sender),
                    4,
                    new int[]{4, 3, 2},
                    secs -> {
                        sounds.get("player-back-tp-countdown").play(sender);
                        return ColorUtils.color(
                                MLPMessages.PLAYER_BACK_TP_COUNTDOWN.get(),
                                Placeholder.unparsed("time", String.valueOf(secs - 1))
                        );
                    },
                    completionReason -> {
                        if (completionReason == Task.CompletionReason.CANCELLED) {
                            sounds.get("player-back-tp-countdown-cancelled").play(sender);
                            sender.sendMessage(ColorUtils.color(
                                    MLPMessages.PLAYER_BACK_TP_COUNTDOWN_CANCELLED.get()
                            ));
                            return;
                        }

                        teleportManager.teleportSafelyAsync(sender, player.getLastDeathData().deathLocation(), false)
                                .thenAccept(result -> {
                                    if (!result) return;

                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_BACK_SUCCESS.get()));
                                    sounds.get("player-back-success").play(sender);
                                })
                                .exceptionally(ex -> {
                                    ErrorLog.unexpectedError(
                                            DebugSource.PLAYER_TP,
                                            sender,
                                            "Failed exceptionally to teleport to last death location",
                                            ex
                                    );
                                    return null;
                                });
                    }
            ));
        });
    }
}
