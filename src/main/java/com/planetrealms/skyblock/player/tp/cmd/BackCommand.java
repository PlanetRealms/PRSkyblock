package com.planetrealms.skyblock.player.tp.cmd;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.config.PlayerConfig;
import com.planetrealms.skyblock.player.tp.PlayerTeleportCountdownTask;
import com.planetrealms.skyblock.player.tp.PlayerTeleportManager;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.task.Task;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import java.util.Set;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class BackCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PRSounds sounds = INSTANCE.getSounds();
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    public BackCommand() {
        super("back");

        this.executesPlayer((sender, args) -> {
            final PRPlayer player = playerManager.getFromCache(sender.getUniqueId());

            final long expiryMillis = PlayerConfig.BACK_CMD_EXPIRY_MILLIS.get();
            if (player.getLastDeathData() == null
                    || (player.getLastDeathData().deathTime() + expiryMillis < System.currentTimeMillis())) {
                sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_BACK_NO_LOCATION.get()));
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
                                PRMessages.PLAYER_BACK_TP_COUNTDOWN.get(),
                                Placeholder.unparsed("time", String.valueOf(secs - 1))
                        );
                    },
                    completionReason -> {
                        if (completionReason == Task.CompletionReason.CANCELLED) {
                            sounds.get("player-back-tp-countdown-cancelled").play(sender);
                            sender.sendMessage(ColorUtils.color(
                                    PRMessages.PLAYER_BACK_TP_COUNTDOWN_CANCELLED.get()
                            ));
                            return;
                        }

                        teleportManager.teleportSafelyAsync(sender, player.getLastDeathData().deathLocation(), false)
                                .thenAccept(result -> {
                                    if (!result) return;

                                    sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_BACK_SUCCESS.get()));
                                    sounds.get("player-back-success").play(sender);
                                })
                                .exceptionally(ex -> {
                                    DEBUG_LOGGER.error(
                                            DebugSourceImpl.PLAYER_TP,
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
