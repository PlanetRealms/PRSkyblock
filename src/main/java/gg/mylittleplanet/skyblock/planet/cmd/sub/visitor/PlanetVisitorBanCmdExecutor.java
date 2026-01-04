package gg.mylittleplanet.skyblock.planet.cmd.sub.visitor;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import gg.mylittleplanet.skyblock.planet.remote.event.player.visitor.RemotePlanetVisitorBanEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.skyblock.player.deferred_messages.DeferredMessage;
import gg.mylittleplanet.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bson.types.ObjectId;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.closeMemberSettingsGUI;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.notifyMembers;

// FIXME finish because visitor will not get a msg he's banned right now I think
//
public class PlanetVisitorBanCmdExecutor extends PlanetCommandExecutor {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlayerTeleportManager TELEPORT_MANAGER = INSTANCE.getPlayerTeleportManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final PlayerDeferredMessagesManager DEFERRED_MESSAGES_MANAGER = INSTANCE.getPlayerDeferredMessagesManager();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final UUID playerId = sender.getUniqueId();

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-visitor-ban"))
            return;

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-visitor-ban", 1000))
            return;

        final String visitorName = args.getUnchecked(0);
        assert visitorName != null;
        final UUID visitorId = PLAYER_MANAGER.getPlayerIdByName(visitorName);

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);

            PLANET_MANAGER.runActionLocalOrRemoteSync(
                    "planet_visitor_ban_cmd",
                    sender,
                    planetId,
                    planet -> {
                        if (this.handleVisitorAlreadyBanned(
                                sender,
                                visitorId,
                                visitorName,
                                planet.getPlanetData().getBannedVisitors()
                        )) return;

                        planet.banVisitor(visitorId);

                        final Player visitorPlayer = Bukkit.getPlayer(visitorId);
                        if (visitorPlayer != null)
                            planet.kickVisitor(visitorPlayer);

                        notifySenderAndMembersAboutVisitorBan(
                                planetId,
                                playerId,
                                visitorId,
                                visitorName,
                                planet.getPlanetData().getMembersUUIDs(true)
                        );
                    },
                    (server, remotePlanetData) -> {
                        if (this.handleVisitorAlreadyBanned(
                                sender,
                                visitorId,
                                visitorName,
                                remotePlanetData.getBannedVisitors()
                        )) return;

                        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                        remoteEventBus.post(new RemotePlanetVisitorBanEvent(planetId, playerId, visitorId, server));

                        notifySenderAndMembersAboutVisitorBan(
                                remotePlanetData.getPlanetId(),
                                playerId,
                                visitorId,
                                visitorName,
                                remotePlanetData.getMembersUUIDs(true)
                        );
                    },
                    () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-visitor-ban", 3000)
            );
        }));
    }


    private boolean handleVisitorAlreadyBanned(
            @NotNull Player sender,
            @NotNull UUID visitorId,
            @NotNull String visitorName,
            @NotNull Set<@NotNull UUID> bannedVisitors
    ) {
        if (bannedVisitors.contains(visitorId)) {
            INSTANCE.getSounds().get("planet-player-already-banned-visitor").play(sender);
            sender.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_PLAYER_ALREADY_BANNED_VISITOR.get(),
                    Placeholder.parsed("player", visitorName)
            ));
            return true;
        }
        return false;
    }

    public static void notifyBannedVisitor(
            @NotNull UUID planetId,
            @NotNull UUID targetId,
            @NotNull String targetName
    ) {
        // FIXME add msg and sound and probs rename it lol
//        final Component msg = ColorUtils.color(
//                MLPMessages.PLANET_YOU_WERE_BANNED_AS_VISITOR_NOTIFY_OFFLINE.get(),
//                Placeholder.parsed("planet_id", planetId.toString())
//        );
//        final String sound = "planet-you-were-banned-as-visitor";
//
//        if (!PLAYER_MANAGER.isOnline(targetId)) {
//            final String message = MiniMessage.miniMessage().serialize(msg);
//            // FIXME remove if unbanned later on
//            final DeferredMessage deferredMessage = new DeferredMessage(
//                    new ObjectId(),
//                    targetId,
//                    message,
//                    sound,
//                    -1,
//                    "planet_visitor_ban_notification",
//                    Map.of(
//                            "planet_id", planetId.toString(),
//                            "visitor_id", targetId.toString()
//                    )
//            );
//            DEFERRED_MESSAGES_MANAGER.addValue(targetId, deferredMessage);
//            return;
//        }
//
//        final Player targetPlayer = Bukkit.getPlayer(targetId);
//        if (targetPlayer != null) {
//            targetPlayer.sendMessage(msg);
//            SOUNDS.get(sound).play(targetPlayer);
//        }
    }

    public static void notifySenderAndMembersAboutVisitorBan(
            @NotNull UUID planetId,
            @NotNull UUID playerId,
            @NotNull UUID targetId,
            @NotNull String targetName,
            @NotNull Set<UUID> members
    ) {
        final Player sender = Bukkit.getPlayer(playerId);
        if (sender != null)
            notifySenderAboutVisitorBan(sender, targetName);

        notifyMembersAboutVisitorBan(
                members,
                playerId,
                targetName
        );

        TELEPORT_MANAGER.teleportPlayerAwayFromPlanet(targetId, planetId);
        closeMemberSettingsGUI(planetId, targetId);
    }

    public static void notifySenderAboutVisitorBan(@NotNull Player sender, @NotNull String visitorName) {
        sender.sendMessage(ColorUtils.color(
                MLPMessages.PLANET_VISITOR_BANNED.get(),
                Placeholder.parsed("player", visitorName)
        ));
        SOUNDS.get("planet-visitor-banned").play(sender);
    }

    public static void notifyMembersAboutVisitorBan(
            @NotNull Set<UUID> members,
            @NotNull UUID callerId,
            @NotNull String targetName
    ) {
        final String senderName = PLAYER_MANAGER.getPlayerNameByIdSafe(callerId);

        final Component msg = ColorUtils.color(
                MLPMessages.PLANET_VISITOR_BANNED_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", senderName),
                Placeholder.parsed("kicked_player", targetName)
        );
        notifyMembers(members, callerId, msg, SOUNDS.get("planet-visitor-banned-notify-members"));
    }
}
