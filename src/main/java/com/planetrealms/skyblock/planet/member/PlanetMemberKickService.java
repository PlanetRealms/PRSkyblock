package com.planetrealms.skyblock.planet.member;

import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.communication.player.member.PlanetMemberKickRequest;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.deferred_messages.DeferredMessageMetadataKeys;
import com.planetrealms.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import com.planetrealms.skyblock.player.tp.PlayerTeleportManager;
import com.planetrealms.skyblock.server.remote.RequestContext;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.planet.PlanetUtils.closeMemberSettingsGUI;
import static com.planetrealms.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;
import static com.planetrealms.skyblock.planet.PlanetUtils.removePlanetFromPlayerData;
import static com.planetrealms.skyblock.planet.PlanetUtils.removePlayerFromPlanetData;

/**
 * Owns both sides of the planet member kick operation. Handlers adapt incoming
 * RPCs to applyLocally; commands never create handlers.
 */
@NotNullByDefault
public final class PlanetMemberKickService {
    private final PRSkyblock plugin;
    private final TaskScheduler taskScheduler;
    private final BackendRequestExecutor requestExecutor;
    private final PlanetDataManager planetDataManager;
    private final PRPlayerManager playerManager;
    private final PlayerDeferredMessagesManager deferredMessagesManager;
    private final PRSounds sounds;
    private final PlayerTeleportManager teleportManager;

    public PlanetMemberKickService(PRSkyblock plugin) {
        this.plugin = plugin;
        this.taskScheduler = plugin.getTaskScheduler();
        this.requestExecutor = plugin.getBackendRequestExecutor();
        this.planetDataManager = plugin.getPlanetDataManager();
        this.playerManager = plugin.getPlayerManager();
        this.deferredMessagesManager = plugin.getPlayerDeferredMessagesManager();
        this.sounds = plugin.getSounds();
        this.teleportManager = plugin.getPlayerTeleportManager();
    }

    public CompletableFuture<Boolean> kickOnPlanetOwner(
            String targetServer,
            UUID planetId,
            UUID senderId,
            UUID targetId
    ) {
        final PlanetMemberKickRequest request = new PlanetMemberKickRequest(
                planetId,
                senderId,
                targetId,
                PlanetMemberKickRequest.HandlingType.PLANET
        );
        return requestExecutor.execute(
                targetServer,
                request,
                () -> this.applyLocally(request),
                RequestContext.positiveReply(
                        DebugSourceImpl.PLANET_INSTANCE,
                        "planet-side kick for " + targetId + " from " + planetId
                )
        );
    }

    public CompletableFuture<Boolean> applyLocally(
            PlanetMemberKickRequest request
    ) {
        return taskScheduler.supplySync(plugin, () -> this.applyOnMainThread(request));
    }

    private boolean applyOnMainThread(PlanetMemberKickRequest request) {
        final UUID senderId = request.getPlayerId();
        final UUID planetId = request.getPlanetId();
        final UUID targetId = request.getKickedPlayerId();

        switch (request.getHandlingType()) {
            case PLAYER -> {
                final PRPlayer player = playerManager.getFromCache(targetId);
                if (player == null) {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_INSTANCE,
                            "Could not remove planet " + planetId + " from player " + targetId + " because player data is null in cache"
                    );
                    return false;
                }
                removePlanetFromPlayerData(
                        player,
                        planetId
                );
            }
            case PLANET -> {
                final PlanetData planetData = planetDataManager.getFromCache(planetId);
                if (planetData == null) {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_INSTANCE,
                            "Could not kick player " + targetId + " from planet " + planetId + " because planet data is null in cache"
                    );
                    return false;
                }
                removePlayerFromPlanetData(
                        targetId,
                        planetData
                );
                this.handlePlayerKick(
                        planetId,
                        targetId,
                        senderId,
                        planetData.getMembersUUIDs(true)
                );
            }
        }
        return true;
    }

    /**
     * Retains the existing two-phase kick behaviour: player-side cleanup is
     * dispatched independently of player messages and teleportation. This is
     * not an atomic distributed transaction.
     */
    public void handlePlayerKick(
            UUID planetId,
            UUID targetId,
            @Nullable UUID senderId,
            Set<UUID> members
    ) {
        final PlanetMemberKickRequest request = new PlanetMemberKickRequest(
                planetId,
                senderId,
                targetId,
                PlanetMemberKickRequest.HandlingType.PLAYER
        );
        final String targetServer = playerManager.getServerByPlayerId(targetId);
        if (targetServer == null) {
            this.removePlanetFromOfflinePlayerDataAsync(planetId, targetId, request);
        } else {
            this.dispatchPlayerKick(targetServer, request);
        }

        final Set<UUID> filteredMembers = new HashSet<>(members);
        filteredMembers.remove(targetId);

        final String targetName = playerManager.getPlayerNameByIdSafe(targetId);
        this.notifyEveryoneAboutPlayerKick(
                planetId,
                senderId,
                targetId,
                targetName,
                filteredMembers
        );
    }

    private void dispatchPlayerKick(String targetServer, PlanetMemberKickRequest request) {
        requestExecutor.execute(
                targetServer,
                request,
                () -> this.applyLocally(request),
                RequestContext.positiveReply(
                        DebugSourceImpl.PLANET_INSTANCE,
                        "player-side kick for " + request.getKickedPlayerId() + " from " + request.getPlanetId()
                )
        );
    }

    private void removePlanetFromOfflinePlayerDataAsync(
            UUID planetId,
            UUID targetId,
            PlanetMemberKickRequest request
    ) {
        taskScheduler.schedule(Tasks.async(plugin, _ -> {
            final String currentServer = playerManager.getServerByPlayerId(targetId);
            if (currentServer != null) {
                this.dispatchPlayerKick(currentServer, request);
                return;
            }

            final PRPlayer offlinePlayer = playerManager.get(targetId, false);
            if (offlinePlayer == null) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.PLANET_INSTANCE,
                        "Could not remove planet " + planetId + " from offline player " + targetId + " because player data could not be loaded"
                );
                return;
            }

            final String recheckedServer = playerManager.getServerByPlayerId(targetId);
            if (recheckedServer != null) {
                this.dispatchPlayerKick(recheckedServer, request);
                return;
            }

            if (!planetId.equals(offlinePlayer.getMemberPlanet()))
                return;

            removePlanetFromPlayerData(offlinePlayer, planetId);
        }));
    }

    private void notifySenderAboutPlayerKick(
            UUID senderId,
            UUID planetId,
            UUID playerId
    ) {
        final String targetName = playerManager.getPlayerNameByIdSafe(playerId);

        playerManager.sendMessageToProxyPlayers(
                Set.of(senderId),
                ColorUtils.color(
                        PRMessages.PLANET_KICK_SUCCESS.get(),
                        Placeholder.parsed("planet_owner", playerManager.getPlayerNameByIdSafe(planetId)),
                        Placeholder.parsed("player", targetName)
                )
        );
        playerManager.sendSoundToProxyPlayers(
                Set.of(senderId),
                sounds.get("planet-kick-success")
        );
    }

    private void notifyMembersAboutPlayerKick(
            UUID planetId,
            Set<UUID> members,
            @Nullable UUID callerId,
            String targetName
    ) {
        final String senderName = playerManager.getPlayerNameByIdSafe(callerId);
        final Component message = ColorUtils.color(
                PRMessages.PLANET_KICK_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", senderName),
                Placeholder.parsed("kicked_player", targetName)
        );
        final String soundName = "planet-kick-notify-members";
        notifyAllOnlineMembers(members, callerId, message, sounds.get(soundName));
        deferredMessagesManager.addDeferredMessageToOfflineMembers(
                planetId,
                members,
                message,
                soundName,
                null,
                "planet_kick",
                Map.of()
        );
    }

    private void notifyKickedPlayerAboutKick(
            UUID playerId,
            UUID planetId
    ) {
        final Component message = ColorUtils.color(
                PRMessages.PLANET_KICK_SUCCESS_MEMBER.get(),
                Placeholder.parsed("planet_owner", playerManager.getPlayerNameByIdSafe(planetId))
        );
        final String soundName = "planet-kick-success-member";

        if (playerManager.isOnline(playerId)) {
            playerManager.sendMessageToProxyPlayers(Set.of(playerId), message);
            playerManager.sendSoundToProxyPlayers(Set.of(playerId), sounds.get(soundName));
        } else {
            deferredMessagesManager.addDeferredMessageIfOffline(
                    playerId,
                    message,
                    soundName,
                    null,
                    "planet_kicked_member",
                    Map.of(
                            DeferredMessageMetadataKeys.PLANET_ID, planetId.toString()
                    )
            );
        }
    }

    private void notifyEveryoneAboutPlayerKick(
            UUID planetId,
            @Nullable UUID senderId,
            UUID targetId,
            String targetName,
            Set<UUID> members
    ) {
        if (senderId != null)
            this.notifySenderAboutPlayerKick(senderId, planetId, targetId);

        this.notifyKickedPlayerAboutKick(
                targetId,
                planetId
        );
        this.notifyMembersAboutPlayerKick(
                planetId,
                members,
                senderId,
                targetName
        );

        teleportManager.teleportPlayerAwayFromPlanet(targetId, planetId);
        closeMemberSettingsGUI(planetId, targetId);
    }
}
