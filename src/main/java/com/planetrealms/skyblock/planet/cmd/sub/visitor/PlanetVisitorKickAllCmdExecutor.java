package com.planetrealms.skyblock.planet.cmd.sub.visitor;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.communication.player.visitor.PlanetVisitorKickAllRequest;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

public class PlanetVisitorKickAllCmdExecutor extends PlanetCommandExecutor {
    private static final BackendRequestExecutor REQUEST_EXECUTOR = INSTANCE.getBackendRequestExecutor();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();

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

                        
                        REQUEST_EXECUTOR.forwardBoolean(
                                server,
                                new PlanetVisitorKickAllRequest(planetId, playerId),
                                DebugSourceImpl.PLANET_INSTANCE,
                                "kick all visitors on planet " + planetId
                        );
                    },
                    () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-visitor-kickall", 3000),
                    true
            );
        }));
    }

    private static boolean handlePreKickChecks(RemotePlanetData remotePlanetData, Player sender) {
        if (!remotePlanetData.hasVisitors()) {
            sender.sendMessage(ColorUtils.color(
                    PRMessages.PLANET_VISITOR_KICK_ALL_NO_VISITORS.get()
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
                ColorUtils.color(PRMessages.PLANET_VISITOR_ALL_KICKED.get())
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
                PRMessages.PLANET_VISITOR_ALL_KICKED_NOTIFY_MEMBERS.get(),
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
