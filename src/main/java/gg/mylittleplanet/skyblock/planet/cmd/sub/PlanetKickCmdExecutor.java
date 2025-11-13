package gg.mylittleplanet.skyblock.planet.cmd.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commandapi.executors.PlayerCommandExecutor;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.member.PlanetMember;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetMember;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetMemberKickEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.*;

public class PlanetKickCmdExecutor implements PlayerCommandExecutor {
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final String SERVER_ID = INSTANCE.getServerId();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();

    @Override
    public void run(Player sender, CommandArguments args)  {
        final UUID targetId = args.getUnchecked(0);
        if (targetId == null) return; // this happens when action is on cooldown

        final UUID senderId = sender.getUniqueId();

        if (targetId.equals(senderId)) {
            sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_KICK_YOURSELF.get()));
            SOUNDS.get("planet-kick-yourself").play(sender);
            return;
        }

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-kick", 1500))
            return;

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created"))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(senderId);

            // owner of the planet cannot be kicked
            if (planetId.equals(targetId)) {
                sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_KICK_OWNER.get()));
                SOUNDS.get("planet-kick-owner").play(sender);
                return;
            }

            final String targetName = PLAYER_MANAGER.getPlayerNameByIdSafe(targetId);
            final String targetServer = REMOTE_PLANET_MANAGER.getServerByPlanetId(planetId);

            // If the planet is loaded on a remote server, kick the player there
            if (targetServer != null) {
                final RemotePlanetData remotePlanetData = REMOTE_PLANET_MANAGER.getPlanetDataByPlanetId(targetServer, planetId);

                final RemotePlanetMember remoteMember = remotePlanetData.getMembers().get(targetId);

                // player is not a member of the planet
                if (remoteMember == null) {
                    sender.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_PLAYER_NOT_MEMBER.get(),
                            Placeholder.parsed("player", targetName)
                    ));
                    SOUNDS.get("planet-player-not-member").play(sender);
                    return;
                }

                if (!PlanetMemberPermissionCheck.passPermissionCheck(
                        sender,
                        remotePlanetData,
                        PlanetMemberSettingImpl.KICK_MEMBERS
                )) return;

                REMOTE_PLANET_MANAGER.kickRemotePlanetMember(senderId, targetServer, planetId, targetId);
                notifyEveryoneAboutPlayerKick(
                        planetId,
                        senderId,
                        targetId,
                        targetName,
                        remotePlanetData.getMembersUUIDs(true),
                        true
                );
                return;
            }

            final PlanetData planetData = PLANET_DATA_MANAGER.get(planetId, false);
            // the argument handles the case where the planet is not created
            assert planetData != null;

            final PlanetMember targetMember = planetData.getMembers().get(targetId);

            // player is not a member of the planet
            if (targetMember == null) {
                sender.sendMessage(ColorUtils.color(
                        MLPMessages.PLANET_PLAYER_NOT_MEMBER.get(),
                        Placeholder.parsed("player", targetName)
                ));
                SOUNDS.get("planet-player-not-member").play(sender);
                return;
            }

            if (!PlanetMemberPermissionCheck.passPermissionCheck(
                    sender,
                    planetData,
                    PlanetMemberSettingImpl.KICK_MEMBERS
            )) return;

            removePlayerFromPlanetData(
                    targetId,
                    planetData
            );

            handlePlayerKick(
                    planetId,
                    targetId,
                    senderId,
                    planetData.getMembersUUIDs(true)
            );

            final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
            remoteEventBus.post(new RemotePlanetMemberKickEvent(
                    planetId,
                    senderId,
                    targetId,
                    SERVER_ID
            ));
        }));
    }

    public static void notifySenderAboutPlayerKick(Player sender, UUID planetId, UUID playerId) {
        final String targetName = PLAYER_MANAGER.getPlayerNameByIdSafe(playerId);

        sender.sendMessage(ColorUtils.color(
                MLPMessages.PLANET_KICK_SUCCESS.get(),
                Placeholder.parsed("planet_owner", PLAYER_MANAGER.getPlayerNameByIdSafe(planetId)),
                Placeholder.parsed("player", targetName)
        ));
        SOUNDS.get("planet-kick-success").play(sender);
    }

    public static void notifyMembersAboutPlayerKick(
            @NotNull Set<UUID> members,
            @NotNull UUID callerId,
            @NotNull String targetName,
            boolean deferredMessages
    ) {
        final String senderName = PLAYER_MANAGER.getPlayerNameByIdSafe(callerId);

        final Component msg = ColorUtils.color(
                MLPMessages.PLANET_KICK_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", senderName),
                Placeholder.parsed("kicked_player", targetName)
        );
        final String sound = "planet-kick-notify-members";

        notifyMembers(members, callerId, msg, sound);

        if (deferredMessages) {
            addDeferredMessageToOfflineMembers(
                    members,
                    msg,
                    sound,
                    -1,
                    "planet_kick",
                    Map.of()
            );
        }
    }

    public static void notifyKickedPlayerAboutKick(
            @NotNull UUID playerId,
            @NotNull UUID planetId,
            boolean deferredMessages
    ) {
        final Component msg = ColorUtils.color(
                MLPMessages.PLANET_KICK_SUCCESS_MEMBER.get(),
                Placeholder.parsed("planet_owner", PLAYER_MANAGER.getPlayerNameByIdSafe(planetId))
        );
        final String sound = "planet-kick-success-member";

        final Player kickedPlayer = Bukkit.getPlayer(playerId);
        if (kickedPlayer != null) {
            kickedPlayer.sendMessage(msg);
            SOUNDS.get(sound).play(kickedPlayer);
        } else if (deferredMessages) {
            addDeferredMessageToOfflineMembers(
                    Set.of(playerId),
                    msg,
                    sound,
                    -1,
                    "planet_kick",
                    Map.of()
            );
        }
    }

    public static void notifyEveryoneAboutPlayerKick(
            @NotNull UUID planetId,
            @NotNull UUID playerId,
            @NotNull UUID targetId,
            @NotNull String targetName,
            @NotNull Set<UUID> members,
            boolean deferredMessages
    ) {
        final Player sender = Bukkit.getPlayer(playerId);
        if (sender != null)
            notifySenderAboutPlayerKick(sender, planetId, targetId);

        notifyKickedPlayerAboutKick(
                targetId,
                planetId,
                deferredMessages
        );
        notifyMembersAboutPlayerKick(
                members,
                playerId,
                targetName,
                deferredMessages
        );

        teleportPlayerAwayFromPlanet(targetId, planetId);
        closeMemberSettingsGUI(planetId, targetId);
    }

    public static void handlePlayerKick(
            @NotNull UUID planetId,
            @NotNull UUID targetId,
            @NotNull UUID senderId,
            @NotNull Set<UUID> members
    ) {
        final @Nullable String playerServerId = PLAYER_MANAGER.getServerByPlayerId(targetId);

        final boolean onlineOnRemoteServer = playerServerId != null && !playerServerId.equals(SERVER_ID);
        // if the player is not online on some other server, we can safely remove the planet from his player data here
        // otherwise we need to make sure to remove the planet from his player data on the remote server because
        // that's where the player data is currently loaded
        if (!onlineOnRemoteServer) {
            final MLPPlayer targetPlayer = PLAYER_MANAGER.get(targetId, false);
            removePlanetFromPlayerData(targetPlayer, planetId);
        }

        final String targetName = PLAYER_MANAGER.getPlayerNameByIdSafe(targetId);
        notifyEveryoneAboutPlayerKick(
                planetId,
                senderId,
                targetId,
                targetName,
                members,
                true
        );
    }
}
