package gg.mylittleplanet.skyblock.planet.cmd.sub.visitor;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.player.visitor.RemotePlanetVisitorKickAllEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.message_queue.RemoteEventBus;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

public class PlanetVisitorKickAllCmdExecutor extends PlanetCommandExecutor {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final UUID playerId = sender.getUniqueId();

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-visitor-kickall"))
            return;

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-visitor-kickall", 1000))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);

            PLANET_MANAGER.runActionLocalOrRemoteSync(
                    "planet_visitor_kickall_cmd",
                    sender,
                    planetId,
                    planet -> {
                        if (handlePreKickChecks(
                                RemotePlanetData.of(planet),
                                sender
                        )) return;

                        handleKickAll(planet, playerId);
                    },
                    (server, remotePlanetData) -> {
                        if (handlePreKickChecks(
                                remotePlanetData,
                                sender
                        )) return;

                        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                        remoteEventBus.postToServer(new RemotePlanetVisitorKickAllEvent(planetId, playerId), server);
                    },
                    () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-visitor-kickall", 3000),
                    true
            );
        }));
    }

    private static boolean handlePreKickChecks(RemotePlanetData remotePlanetData, Player sender) {
        if (remotePlanetData.getVisitorsUUIDs().isEmpty()) {
            sender.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_VISITOR_KICK_ALL_NO_VISITORS.get()
            ));
            SOUNDS.get("planet-visitor-kick-all-no-visitors").play(sender);
            return true;
        }

        return false;
    }

    public static void notifySenderAndMembersAboutKick(
            @NotNull UUID playerId,
            @NotNull Set<UUID> members
    ) {
        notifySenderAboutVisitorKick(playerId);

        notifyMembersAboutVisitorKick(
                members,
                playerId
        );
    }

    public static void notifySenderAboutVisitorKick(@NotNull UUID senderId) {
        PLAYER_MANAGER.sendMessageToProxyPlayers(
                Set.of(senderId),
                ColorUtils.color(MLPMessages.PLANET_VISITOR_ALL_KICKED.get())
        );
        PLAYER_MANAGER.sendSoundToProxyPlayers(
                Set.of(senderId),
                SOUNDS.get("planet-visitor-all-kicked")
        );
    }

    private static void notifyMembersAboutVisitorKick(
            @NotNull Set<UUID> members,
            @NotNull UUID callerId
    ) {
        final String senderName = PLAYER_MANAGER.getPlayerNameByIdSafe(callerId);

        final Component msg = ColorUtils.color(
                MLPMessages.PLANET_VISITOR_ALL_KICKED_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", senderName)
        );
        notifyAllOnlineMembers(members, callerId, msg, SOUNDS.get("planet-visitor-all-kicked-notify-members"));
    }

    public static void handleKickAll(@NotNull PlanetInstance planet, @NotNull UUID senderId) {
        final PlanetData planetData = planet.getPlanetData();
        final UUID planetId = planetData.getPlanetId();

        notifySenderAndMembersAboutKick(
                planetId,
                planetData.getMembersUUIDs(true)
        );
        for (Player visitor : planetData.getVisitors()) {
            PlanetVisitorKickCmdExecutor.notifyVisitorAboutKick(
                    planetId,
                    senderId,
                    visitor
            );
            planet.kickVisitor(visitor);
        }
    }
}
