package com.planetrealms.skyblock.planet.cmd.sub;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.skyblock.planet.pvp.PlanetPVPMode;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.settings.PlanetSettingImpl;
import com.planetrealms.skyblock.player.PRPlayer;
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

// FIXME what if member warps to his own planet? Does it still add him as online etc. etc.?
// Answer: The player is already added as online when they join the server.
public class PlanetWarpCmdExecutor extends PlanetCommandExecutor {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlayerTeleportManager TELEPORT_MANAGER = INSTANCE.getPlayerTeleportManager();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final String targetName = args.getUnchecked(1);
        assert targetName != null;

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-warp"))
            return;

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-warp", 1500))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID targetPlayerId = PLAYER_MANAGER.getPlayerIdByName(targetName);
            // player doesn't have a planet created yet
            if (targetPlayerId == null) {
                sender.sendMessage(ColorUtils.color(
                        PRMessages.PLAYER_PLANET_NOT_FOUND.get(),
                        Placeholder.parsed("player", targetName)
                ));
                SOUNDS.get("player-planet-not-found").play(sender);
                return;
            }
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(targetPlayerId);
            final PRPlayer prPlayer = PLAYER_MANAGER.getFromCache(sender.getUniqueId());

            warpToPlanet(prPlayer, planetId, targetName);
        }));
    }

    public static void warpToPlanet(
            @NotNull PRPlayer prPlayer,
            @NotNull UUID planetId,
            @NotNull String targetName
    ) {
        final Player sender = prPlayer.getOnlinePlayer();
        PLANET_MANAGER.runActionLocalOrRemoteSync(
                "planet_warp_cmd",
                sender,
                planetId,
                planet -> {
                    // planet home is not public
                    if (TELEPORT_MANAGER.handleFailedPlanetWarpChecks(
                            sender,
                            RemotePlanetData.of(planet.getPlanetData())
                    )) return;

                    runWarpWithCountdown(
                            sender,
                            planetId,
                            ((PlanetPVPMode) planet.getPlanetData().getSettings().getSetting(PlanetSettingImpl.PVP).getValue()),
                            () -> planet.warpPlayer(sender)
                    );
                },
                (server, remotePlanetData) -> {
                    if (TELEPORT_MANAGER.handleFailedPlanetWarpChecks(
                            sender,
                            remotePlanetData
                    )) return;

                    runWarpWithCountdown(
                            sender,
                            planetId,
                            ((PlanetPVPMode) remotePlanetData.getSettings().getSetting(PlanetSettingImpl.PVP).getValue()),
                            () -> REMOTE_PLANET_MANAGER.warpToRemotePlanet(prPlayer, server, remotePlanetData.getPlanetId())
                    );
                },
                () -> {
                    COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-warp", 3000);
                    // FIXME figure out if we can use this message too
//                    sender.sendMessage(ColorUtils.color(
//                            PRMessages.PLAYER_PLANET_NOT_FOUND.get(),
//                            Placeholder.parsed("player", targetName)
//                    ));
//                    SOUNDS.get("player-planet-not-found").play(sender);
                },
                false
        );
    }

    private static void runWarpWithCountdown(@NotNull Player player, @NotNull UUID planetId, @NotNull PlanetPVPMode pvpMode, @NotNull Runnable action) {
        // warn about pvp mode
        if (pvpMode == PlanetPVPMode.EVERYONE) {
            player.sendMessage(ColorUtils.color(
                    PRMessages.PLANET_WARP_PVP_WARNING.get()
            ));
            SOUNDS.get("planet-warp-pvp-warning").play(player);
        }

        final String planetOwnerName = PLAYER_MANAGER.getPlayerNameByIdSafe(planetId);
        TELEPORT_MANAGER.teleportWithCountdown(player, new PlayerTeleportCountdownTask(
                INSTANCE,
                Set.of(player),
                4,
                new int[]{4, 3, 2},
                secs -> {
                    SOUNDS.get("planet-warp-tp-countdown").play(player);
                    return ColorUtils.color(
                            PRMessages.PLANET_WARP_TP_COUNTDOWN.get(),
                            Placeholder.unparsed("time", String.valueOf(secs - 1)),
                            Placeholder.parsed("planet_owner", planetOwnerName)
                    );
                },
                completionReason -> {
                    if (completionReason == Task.CompletionReason.CANCELLED) {
                        SOUNDS.get("planet-warp-tp-countdown-cancelled").play(player);
                        player.sendMessage(ColorUtils.color(
                                PRMessages.PLANET_WARP_TP_COUNTDOWN_CANCELLED.get(),
                                Placeholder.parsed("planet_owner", planetOwnerName)
                        ));
                        return;
                    }

                    action.run();
                }
        ));
    }
}
