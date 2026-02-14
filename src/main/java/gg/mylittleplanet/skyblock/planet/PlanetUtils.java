package gg.mylittleplanet.skyblock.planet;

import gg.mylittleplanet.protocol.sound.MLPSound;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.member.event.PlanetMemberRemoveEvent;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingsGUI;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetDataUpdateEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.deferred_messages.DeferredMessage;
import gg.mylittleplanet.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import gg.mylittleplanet.toolkit.message_queue.RemoteEventBus;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bson.types.ObjectId;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@UtilityClass
public class PlanetUtils {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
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
            @Nullable MLPSound sound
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
            @Nullable MLPSound sound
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
            @NotNull MLPPlayer player,
            @NotNull UUID planetId
    ) {
        player.removeMemberPlanet();
        // need to remove planet homes as well
        player.getHomes().clear();

        PLAYER_MANAGER.saveValue(player);
    }

    public static void removePlayerFromPlanetData(
            @NotNull UUID playerId,
            @NotNull PlanetData planetData
    ) {
        planetData.removeMember(playerId);
        planetData.removeSavedPlayerLocation(playerId);
        PLANET_DATA_MANAGER.saveValue(planetData);

        final PlanetInstance instance = PLANET_MANAGER.get(planetData.getPlanetId());

        new PlanetMemberRemoveEvent(instance, playerId).callEvent();

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        // the planet data has changed, we need to notify other servers about it
        remoteEventBus.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(planetData)));
    }

    public static void closeMemberSettingsGUI(@NotNull UUID planetId, @NotNull UUID playerId) {
        Bukkit.getOnlinePlayers().stream()
                .map(player -> player.getOpenInventory().getTopInventory())
                .filter(inv -> inv.getHolder() instanceof PlanetMemberSettingsGUI)
                .map(inv -> (PlanetMemberSettingsGUI) inv.getHolder())
                .filter(gui -> gui.getPlanetId().equals(planetId) && gui.getPlanetMemberId().equals(playerId))
                .forEach(gui ->
                        TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, ctx ->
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
