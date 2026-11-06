package com.planetrealms.skyblock.planet;

import com.planetrealms.IF.gui.type.util.Gui;
import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.member.event.PlanetMemberRemoveEvent;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingsGUI;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.communication.PlanetDataUpdateNotification;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.deferred_messages.DeferredMessage;
import com.planetrealms.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import com.planetrealms.protocol.communication.BackendCommunicator;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bson.types.ObjectId;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@UtilityClass
public class PlanetUtils {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerDeferredMessagesManager DEFERRED_MESSAGES_MANAGER = INSTANCE.getPlayerDeferredMessagesManager();

    /**
     * Notifies all members online across the proxy with a message and optional sound, excluding the caller if provided.
     *
     * @param members  Set of member UUIDs to notify.
     * @param callerId UUID of the caller to exclude from notification (can be null).
     * @param msg      Message to send to the members.
     * @param sound    Optional sound to play for the members (can be null).
     */
    public static void notifyAllOnlineMembers(
            @NotNull Collection<UUID> members,
            @Nullable UUID callerId,
            @NotNull Component msg,
            @Nullable PRSound sound
    ) {
        final Set<UUID> membersIds = members.stream()
                .filter(memberId -> !memberId.equals(callerId))
                .filter(PLAYER_MANAGER::isOnline)
                .collect(Collectors.toUnmodifiableSet());

        PLAYER_MANAGER.sendMessageToProxyPlayers(membersIds, msg);
        if (sound != null)
            PLAYER_MANAGER.sendSoundToProxyPlayers(membersIds, sound);
    }

    /**
     * Notifies all members online on this server with a message and optional sound, excluding the caller if provided.
     *
     * @param members  Set of member UUIDs to notify.
     * @param callerId UUID of the caller to exclude from notification (can be null).
     * @param msg      Message to send to the members.
     * @param sound    Optional sound to play for the members (can be null).
     */
    public static void notifyLocalMembers(
            @NotNull Set<UUID> members,
            @Nullable UUID callerId,
            @NotNull Component msg,
            @Nullable PRSound sound
    ) {
        members.stream()
                .filter(uuid -> !uuid.equals(callerId))
                .map(Bukkit::getPlayer)
                .filter(onlineMember -> onlineMember != null && onlineMember.isOnline())
                .forEach(onlineMember -> {
                    onlineMember.sendMessage(msg);
                    if (sound != null)
                        sound.play(onlineMember);
                });
    }

    public static void removePlanetFromPlayerData(
            @NotNull PRPlayer player,
            @NotNull UUID planetId
    ) {
        player.removeMemberPlanet();
        // need to remove planet homes as well
        player.getHomes().clear();

        PLAYER_MANAGER.saveValue(player);
    }

    // FIXME we can make this a boolean. Check for the removeMember return
    public static void removePlayerFromPlanetData(
            @NotNull UUID playerId,
            @NotNull PlanetData planetData
    ) {
        PLANET_DATA_MANAGER.removeMember(planetData.getPlanetId(), playerId);
        final PlanetInstance instance = PLANET_MANAGER.get(planetData.getPlanetId());

        new PlanetMemberRemoveEvent(instance, playerId).callEvent();

        final BackendCommunicator communicator = INSTANCE.getCommunicator();
        // the planet data has changed, we need to notify other servers about it
        communicator.broadcast(new PlanetDataUpdateNotification(RemotePlanetData.of(planetData)));
    }

    public static void closeMemberSettingsGUI(@NotNull UUID planetId, @NotNull UUID playerId) {
        Bukkit.getOnlinePlayers().stream()
                .map(player -> player.getOpenInventory().getTopInventory())
                .map(Gui::getGui)
                .filter(PlanetMemberSettingsGUI.class::isInstance)
                .map(PlanetMemberSettingsGUI.class::cast)
                .filter(gui -> gui.getPlanetId().equals(planetId) && gui.getPlanetMemberId().equals(playerId))
                .forEach(gui ->
                        TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, _ ->
                                gui.getInventory().close()
                        ))
                );
    }

    public static void addDeferredMessageToOfflineMembers(@NotNull Set<UUID> members,
                                                          @NotNull Component msg,
                                                          @Nullable String sound,
                                                          @Nullable Date expiresAt,
                                                          @NotNull String type,
                                                          @NotNull Map<String, String> metadata) {
        final Set<UUID> allOnlinePlayers = PLAYER_MANAGER.getOnlinePlayers(true).values().stream()
                .flatMap(biMap -> biMap.keySet().stream())
                .collect(Collectors.toSet());

        final Set<UUID> offlineMembers = new HashSet<>(members);
        offlineMembers.removeAll(allOnlinePlayers);

        // we only want to add messages for offline members
        for (UUID memberId : offlineMembers) {
            final String message = MiniMessage.miniMessage().serialize(msg);
            final DeferredMessage deferredMessage = new DeferredMessage(new ObjectId(), memberId, message, sound, expiresAt, type, metadata);
            DEFERRED_MESSAGES_MANAGER.addValue(memberId, deferredMessage, false);
        }

        DEFERRED_MESSAGES_MANAGER.saveAction();
    }
}
