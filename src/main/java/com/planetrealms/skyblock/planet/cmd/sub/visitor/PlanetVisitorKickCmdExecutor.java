package com.planetrealms.skyblock.planet.cmd.sub.visitor;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.remote.communication.player.visitor.PlanetVisitorKickRequest;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

public class PlanetVisitorKickCmdExecutor extends PlanetCommandExecutor {
    private static final BackendRequestExecutor REQUEST_EXECUTOR = INSTANCE.getBackendRequestExecutor();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final UUID playerId = sender.getUniqueId();

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-visitor-kick"))
            return;

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-visitor-kick", 1000))
            return;

        final UUID visitorId = args.getUnchecked(0);
        assert visitorId != null;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);

            PLANET_MANAGER.runActionLocalOrRemoteSync(
                    "planet_visitor_kick_cmd",
                    sender,
                    planetId,
                    planet -> {
                        final Player visitorPlayer = Bukkit.getPlayer(visitorId);
                        if (visitorPlayer == null) {
                            DEBUG_LOGGER.error(
                                    DebugSourceImpl.PLANET_INSTANCE,
                                    sender,
                                    "Kicking visitor from local planet but visitor is null: visitorId=%s, planetId=%s, kickerId=%s".formatted(
                                            visitorId,
                                            planetId,
                                            playerId
                                    )
                            );
                            return;
                        }
                        handleVisitorKick(
                                planet,
                                playerId,
                                visitorPlayer
                        );
                    },
                    (server, remotePlanetData) -> {
                        
                        REQUEST_EXECUTOR.forwardBoolean(
                                server,
                                new PlanetVisitorKickRequest(planetId, playerId, visitorId),
                                DebugSourceImpl.PLANET_INSTANCE,
                                "visitor kick for " + visitorId + " on planet " + planetId
                        );
                    },
                    () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-visitor-kick", 3000),
                    true
            );
        }));
    }

    public static void notifyVisitorAboutKick(@NotNull UUID planetId, @NotNull UUID senderId, @NotNull Player visitor) {
        visitor.sendMessage(ColorUtils.color(
                PRMessages.PLANET_VISITOR_KICK.get(),
                Placeholder.parsed("planet_owner", PLAYER_MANAGER.getPlayerNameByIdSafe(planetId)),
                Placeholder.parsed("player", PLAYER_MANAGER.getPlayerNameByIdSafe(senderId))
        ));
        SOUNDS.get("planet-visitor-kick").play(visitor);
    }

    public static void notifyEveryoneAboutVisitorKick(
            @NotNull UUID planetId,
            @NotNull UUID playerId,
            @NotNull Player visitor,
            @NotNull Set<UUID> members
    ) {
        final String targetName = visitor.getName();

        notifySenderAboutVisitorKick(playerId, targetName);

        notifyMembersAboutVisitorKick(
                members,
                playerId,
                targetName
        );

        notifyVisitorAboutKick(
                planetId,
                playerId,
                visitor
        );
    }

    public static void notifySenderAboutVisitorKick(@NotNull UUID senderId, @NotNull String visitorName) {
        PLAYER_MANAGER.sendMessageToProxyPlayers(
                Set.of(senderId),
                ColorUtils.color(
                        PRMessages.PLANET_VISITOR_KICKED.get(),
                        Placeholder.parsed("player", visitorName)
                )
        );
        PLAYER_MANAGER.sendSoundToProxyPlayers(
                Set.of(senderId),
                SOUNDS.get("planet-visitor-kicked")
        );
    }

    private static void notifyMembersAboutVisitorKick(
            @NotNull Set<UUID> members,
            @NotNull UUID callerId,
            @NotNull String targetName
    ) {
        final String senderName = PLAYER_MANAGER.getPlayerNameByIdSafe(callerId);

        final Component msg = ColorUtils.color(
                PRMessages.PLANET_VISITOR_KICKED_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", senderName),
                Placeholder.parsed("kicked_player", targetName)
        );
        notifyAllOnlineMembers(members, callerId, msg, SOUNDS.get("planet-visitor-kicked-notify-members"));
    }

    public static void handleVisitorKick(@NotNull PlanetInstance planet, @NotNull UUID senderId, @NotNull Player visitor) {
        final PlanetData planetData = planet.getPlanetData();
        final UUID planetId = planetData.getPlanetId();

        notifyEveryoneAboutVisitorKick(
                planetId,
                senderId,
                visitor,
                planetData.getMembersUUIDs(true)
        );
        planet.kickVisitor(visitor);
    }
}
