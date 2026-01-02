package gg.mylittleplanet.skyblock.planet.cmd.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportCountdownTask;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.toolkit.task.Task;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetHomeCmdExecutor extends PlanetCommandExecutor {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlayerTeleportManager TELEPORT_MANAGER = INSTANCE.getPlayerTeleportManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final UUID playerId = sender.getUniqueId();

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-home"))
            return;

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-home", 1000))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);
            final MLPPlayer mlpPlayer = PLAYER_MANAGER.getFromCache(playerId);

            PLANET_MANAGER.runActionLocalOrRemoteSync(
                    "planet_home_cmd",
                    sender,
                    planetId,
                    planet -> this.runWithCountdown(sender, () -> {
                        final var homeLocData = planet.getPlanetData().getPlanetHomeLocation();
                        System.out.println("HOME LOC = " + homeLocData);
                        planet.joinPlayer(sender, homeLocData != null ? homeLocData.toBukkitLocation() : null);
                    }),
                    (server, remotePlanetData) -> this.runWithCountdown(sender, () -> {
                        final var homeLocData = remotePlanetData.getPlanetHomeLocation();
                        REMOTE_PLANET_MANAGER.joinRemotePlanet(mlpPlayer, server, planetId, homeLocData);
                    }),
                    () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-home", 3000)
            );
        }));
    }


    private void runWithCountdown(@NotNull Player player, @NotNull Runnable action) {
        TELEPORT_MANAGER.teleportWithCountdown(player, new PlayerTeleportCountdownTask(
                INSTANCE,
                Set.of(player),
                4,
                new int[]{4, 3, 2},
                secs -> {
                    SOUNDS.get("planet-home-tp-countdown").play(player);
                    return ColorUtils.color(
                            MLPMessages.PLANET_HOME_TP_COUNTDOWN.get(),
                            Placeholder.unparsed("time", String.valueOf(secs - 1))
                    );
                },
                completionReason -> {
                    if (completionReason == Task.CompletionReason.CANCELLED) {
                        SOUNDS.get("planet-home-tp-countdown-cancelled").play(player);
                        player.sendMessage(ColorUtils.color(
                                MLPMessages.PLANET_HOME_TP_COUNTDOWN_CANCELLED.get()
                        ));
                        return;
                    }

                    action.run();
                }
        ));
    }
}
