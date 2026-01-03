package gg.mylittleplanet.skyblock.planet.cmd.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils;
import gg.mylittleplanet.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.pvp.PlanetPVPMode;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerWarpEvent;
import gg.mylittleplanet.skyblock.planet.settings.PlanetSettingImpl;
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

public class PlanetWarpCmdExecutor extends PlanetCommandExecutor {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final String SERVER_ID = INSTANCE.getServerId();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlayerTeleportManager TELEPORT_MANAGER = INSTANCE.getPlayerTeleportManager();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final String targetName = args.getUnchecked(0);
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
                        MLPMessages.PLAYER_PLANET_NOT_FOUND.get(),
                        Placeholder.parsed("player", targetName)
                ));
                SOUNDS.get("player-planet-not-found").play(sender);
                return;
            }
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(targetPlayerId);
            final MLPPlayer mlpPlayer = PLAYER_MANAGER.getFromCache(sender.getUniqueId());

            warpToPlanet(mlpPlayer, planetId, targetName);
        }));
    }

    private static void handleRemoteWarp(@NotNull MLPPlayer mlpPlayer, @NotNull String targetName, @NotNull String targetServer, @NotNull RemotePlanetData remotePlanetData) {
        final Player sender = mlpPlayer.getOnlinePlayer();
        if (!Boolean.TRUE.equals(remotePlanetData.getSettings().getSetting(PlanetSettingImpl.PUBLIC_WARP).getValue())) {
            sender.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_WARP_NOT_PUBLIC.get(),
                    Placeholder.parsed("player", targetName)
            ));
            SOUNDS.get("planet-warp-not-public").play(sender);
            return;
        }

        REMOTE_PLANET_MANAGER.warpToRemotePlanet(mlpPlayer, targetServer, remotePlanetData.getPlanetId());
        notifyMembersAboutWarpUse(
                remotePlanetData.getMembersUUIDs(true),
                sender.getUniqueId()
        );
    }

    public static void warpToPlanet(
            @NotNull MLPPlayer mlpPlayer,
            @NotNull UUID planetId,
            @NotNull String targetName
    ) {
        final Player sender = mlpPlayer.getOnlinePlayer();
        PLANET_MANAGER.runActionLocalOrRemoteSync(
                "planet_warp_cmd",
                sender,
                planetId,
                planet -> runWarpWithCountdown(
                        sender,
                        ((PlanetPVPMode) planet.getPlanetData().getSettings().getSetting(PlanetSettingImpl.PVP).getValue()),
                        () -> {
                            if (handlePlayerWarp(sender, planet, targetName)) {
                                final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                                remoteEventBus.post(new RemotePlanetPlayerWarpEvent(
                                        planetId,
                                        sender.getUniqueId(),
                                        SERVER_ID
                                ));
                            }
                        }),
                (server, remotePlanetData) ->
                        runWarpWithCountdown(
                                sender,
                                ((PlanetPVPMode) remotePlanetData.getSettings().getSetting(PlanetSettingImpl.PVP).getValue()),
                                () -> handleRemoteWarp(mlpPlayer, targetName, server, remotePlanetData)
                        ),
                () -> {
                    COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-warp", 3000);
                    sender.sendMessage(ColorUtils.color(
                            MLPMessages.PLAYER_PLANET_NOT_FOUND.get(),
                            Placeholder.parsed("player", targetName)
                    ));
                    SOUNDS.get("player-planet-not-found").play(sender);
                }
        );
    }

    private static void runWarpWithCountdown(@NotNull Player player, @NotNull PlanetPVPMode pvpMode, @NotNull Runnable action) {
        // warn about pvp mode
        if (pvpMode == PlanetPVPMode.EVERYONE) {
            player.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_WARP_PVP_WARNING.get()
            ));
            SOUNDS.get("planet-warp-pvp-warning").play(player);
        }
        TELEPORT_MANAGER.teleportWithCountdown(player, new PlayerTeleportCountdownTask(
                INSTANCE,
                Set.of(player),
                4,
                new int[]{4, 3, 2},
                secs -> {
                    SOUNDS.get("planet-warp-tp-countdown").play(player);
                    return ColorUtils.color(
                            MLPMessages.PLANET_WARP_TP_COUNTDOWN.get(),
                            Placeholder.unparsed("time", String.valueOf(secs - 1))
                    );
                },
                completionReason -> {
                    if (completionReason == Task.CompletionReason.CANCELLED) {
                        SOUNDS.get("planet-warp-tp-countdown-cancelled").play(player);
                        player.sendMessage(ColorUtils.color(
                                MLPMessages.PLANET_WARP_TP_COUNTDOWN_CANCELLED.get()
                        ));
                        return;
                    }

                    action.run();
                }
        ));
    }

    public static void notifyMembersAboutWarpUse(
            @NotNull Set<UUID> members,
            @NotNull UUID callerId
    ) {
        final String senderName = PLAYER_MANAGER.getPlayerNameByIdSafe(callerId);
        PlanetCmdUtils.notifyMembers(
                members,
                callerId,
                ColorUtils.color(
                        MLPMessages.PLANET_WARP_USE_NOTIFY_MEMBERS.get(),
                        Placeholder.parsed("player", senderName)
                ),
                SOUNDS.get("planet-warp-use-notify-members")
        );
    }

    public static boolean handlePlayerWarp(
            @NotNull Player bukkitPlayer,
            @NotNull PlanetInstance planet,
            @NotNull String targetName
    ) {
        final PlanetData planetData = planet.getPlanetData();

        // planet home is not public
        if (!Boolean.TRUE.equals(planetData.getSettings().getSetting(PlanetSettingImpl.PUBLIC_WARP).getValue())) {
            bukkitPlayer.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_WARP_NOT_PUBLIC.get(),
                    Placeholder.parsed("planet_owner", targetName)
            ));

            SOUNDS.get("planet-warp-not-public").play(bukkitPlayer);
            return false;
        }

        planet.warpPlayer(bukkitPlayer);
        bukkitPlayer.sendMessage(ColorUtils.color(
                MLPMessages.PLANET_WARP_USE.get(),
                Placeholder.parsed("planet_owner", targetName)
        ));
        SOUNDS.get("planet-warp-use").play(bukkitPlayer);

        notifyMembersAboutWarpUse(planetData.getMembersUUIDs(true), bukkitPlayer.getUniqueId());
        return true;
    }
}
