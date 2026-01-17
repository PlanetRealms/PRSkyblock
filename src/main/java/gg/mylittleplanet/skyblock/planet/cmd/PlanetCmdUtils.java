package gg.mylittleplanet.skyblock.planet.cmd;

import gg.mylittleplanet.protocol.sound.MLPSound;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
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
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerManager;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bson.types.ObjectId;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME not sure if these methods should belong here. Not sure if I like this class at all
@UtilityClass
public class PlanetCmdUtils {
    private static final RemotePlayerManager REMOTE_PLAYER_MANAGER = INSTANCE.getRemotePlayerManager();
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerDeferredMessagesManager DEFERRED_MESSAGES_MANAGER = INSTANCE.getPlayerDeferredMessagesManager();

    public static void notifyAllOnlineMembers(
            @NotNull Set<UUID> members,
            @Nullable UUID callerId,
            @NotNull Component msg,
            @Nullable MLPSound sound
    ) {
        members.stream()
                .filter(memberId -> !memberId.equals(callerId))
                .forEach(memberId -> {
                    final @Nullable Player onlineMember = Bukkit.getPlayer(memberId);
                    if (onlineMember != null && onlineMember.isOnline()) {
                        // online on this server
                        onlineMember.sendMessage(msg);
                        if (sound != null)
                            sound.play(onlineMember);
                    } else if (PLAYER_MANAGER.isOnline(memberId)) {
                        // online on another server
                        REMOTE_PLAYER_MANAGER.sendMessageToProxyPlayer(memberId, msg);
                        if (sound != null)
                            REMOTE_PLAYER_MANAGER.playSoundToProxyPlayer(memberId, sound);
                    }
                });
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

        new PlanetMemberRemoveEvent(planetData, playerId).callEvent();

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

    public static void addDeferredMessageToOfflineMembers(@NotNull Set<UUID> members, @NotNull Component msg, @Nullable String sound, long expiration, @NotNull String type, @NotNull Map<String, String> metadata) {
        final Set<UUID> allOnlinePlayers = PLAYER_MANAGER.getOnlinePlayers(true).values().stream()
                .flatMap(biMap -> biMap.keySet().stream())
                .collect(Collectors.toSet());

        final Set<UUID> offlineMembers = new HashSet<>(members);
        offlineMembers.removeAll(allOnlinePlayers);

        // we only want to add messages for offline members
        for (UUID memberId : offlineMembers) {
            final String message = MiniMessage.miniMessage().serialize(msg);
            final DeferredMessage deferredMessage = new DeferredMessage(new ObjectId(), memberId, message, sound, expiration, type, metadata);
            DEFERRED_MESSAGES_MANAGER.addValue(memberId, deferredMessage);
        }

        DEFERRED_MESSAGES_MANAGER.saveAction();
    }
}
