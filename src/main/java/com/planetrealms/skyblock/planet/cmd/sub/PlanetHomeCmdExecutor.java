package com.planetrealms.skyblock.planet.cmd.sub;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.skyblock.player.tp.PlayerTeleportCountdownTask;
import com.planetrealms.skyblock.player.tp.PlayerTeleportManager;
import com.planetrealms.toolkit.task.Task;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlanetHomeCmdExecutor extends PlanetCommandExecutor {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlayerTeleportManager TELEPORT_MANAGER = INSTANCE.getPlayerTeleportManager();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        if (!INSTANCE.getCommandAccessManager().check(sender, "planet-go")) return;

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-home"))
            return;

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-home", 1000))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, _ -> teleportHomeAsync(sender)));
    }

    /**
     * Teleports a player to their own planet (or the planet they are a member of),
     * loading it locally or remotely if needed. Must be called off the main thread.
     */
    public static void teleportHomeAsync(@NotNull Player sender) {
        final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(sender.getUniqueId());

        PLANET_MANAGER.runActionLocalOrRemoteSync(
                "planet_home_cmd",
                sender,
                planetId,
                planet -> runWithCountdown(sender, () ->
                        planet.joinPlayer(sender, null)
                ),
                (server, _) -> runWithCountdown(sender, () ->
                        REMOTE_PLANET_MANAGER.joinRemotePlanet(sender, server, planetId, null)
                ),
                () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-home", 3000),
                true
        );
    }

    private static void runWithCountdown(@NotNull Player player, @NotNull Runnable action) {
        TELEPORT_MANAGER.teleportWithCountdown(player, new PlayerTeleportCountdownTask(
                INSTANCE,
                Set.of(player),
                4,
                new int[]{4, 3, 2},
                secs -> {
                    SOUNDS.get("planet-home-tp-countdown").play(player);
                    return ColorUtils.color(
                            PRMessages.PLANET_HOME_TP_COUNTDOWN.get(),
                            Placeholder.unparsed("time", String.valueOf(secs - 1))
                    );
                },
                completionReason -> {
                    if (completionReason == Task.CompletionReason.CANCELLED) {
                        SOUNDS.get("planet-home-tp-countdown-cancelled").play(player);
                        player.sendMessage(ColorUtils.color(
                                PRMessages.PLANET_HOME_TP_COUNTDOWN_CANCELLED.get()
                        ));
                        return;
                    }

                    action.run();
                }
        ));
    }
}
