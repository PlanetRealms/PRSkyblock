package gg.mylittleplanet.skyblock.planet.cmd.sub.visitor;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.logger.DebugSource;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetMemberKickEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.closeMemberSettingsGUI;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.notifyMembers;

public class PlanetVisitorKickCmdExecutor extends PlanetCommandExecutor {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlayerTeleportManager TELEPORT_MANAGER = INSTANCE.getPlayerTeleportManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final UUID playerId = sender.getUniqueId();

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-visitor-kick"))
            return;

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-visitor-kick", 1000))
            return;

        final UUID visitorId = args.getUnchecked(0);
        assert visitorId != null;
        final String visitorName = PLAYER_MANAGER.getPlayerNameByIdSafe(visitorId);

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);

            PLANET_MANAGER.runActionLocalOrRemoteSync(
                    "planet_visitor_kick_cmd",
                    sender,
                    planetId,
                    planet -> {
                        final Player visitorPlayer = Bukkit.getPlayer(visitorId);
                        if (visitorPlayer == null) {
                            ErrorLog.unexpectedError(
                                    DebugSource.PLANET_VISITORS,
                                    sender,
                                    "Kicking visitor from local planet but visitor is null: visitorId=%s, planetId=%s, kickerId=%s".formatted(
                                            visitorId,
                                            planetId,
                                            playerId
                                    )
                            );
                            return;
                        }
                        planet.kickVisitor(visitorPlayer);
                        notifySenderAndMembersAboutVisitorKick(
                                planetId,
                                playerId,
                                visitorId,
                                visitorName,
                                planet.getPlanetData().getMembersUUIDs(true)
                        );
                    },
                    (server, remotePlanetData) -> {
                        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                        remoteEventBus.post(new RemotePlanetMemberKickEvent(planetId, playerId, visitorId, server));
                        notifySenderAndMembersAboutVisitorKick(
                                planetId,
                                playerId,
                                visitorId,
                                visitorName,
                                remotePlanetData.getMembersUUIDs(true)
                        );
                    },
                    () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-visitor-kick", 3000)
            );
        }));
    }

    public static void notifySenderAndMembersAboutVisitorKick(
            @NotNull UUID planetId,
            @NotNull UUID playerId,
            @NotNull UUID targetId,
            @NotNull String targetName,
            @NotNull Set<UUID> members
    ) {
        final Player sender = Bukkit.getPlayer(playerId);
        if (sender != null)
            notifySenderAboutVisitorKick(sender, targetName);

        notifyMembersAboutVisitorKick(
                members,
                playerId,
                targetName
        );

        TELEPORT_MANAGER.teleportPlayerAwayFromPlanet(targetId, planetId);
        closeMemberSettingsGUI(planetId, targetId);
    }

    public static void notifySenderAboutVisitorKick(@NotNull Player sender, @NotNull String visitorName) {
        sender.sendMessage(ColorUtils.color(
                MLPMessages.PLANET_VISITOR_KICKED.get(),
                Placeholder.parsed("player", visitorName)
        ));
        SOUNDS.get("planet-visitor-kicked").play(sender);
    }

    public static void notifyMembersAboutVisitorKick(
            @NotNull Set<UUID> members,
            @NotNull UUID callerId,
            @NotNull String targetName
    ) {
        final String senderName = PLAYER_MANAGER.getPlayerNameByIdSafe(callerId);

        final Component msg = ColorUtils.color(
                MLPMessages.PLANET_VISITOR_KICKED_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", senderName),
                Placeholder.parsed("kicked_player", targetName)
        );
        notifyMembers(members, callerId, msg, SOUNDS.get("planet-visitor-kicked-notify-members"));
    }
}
