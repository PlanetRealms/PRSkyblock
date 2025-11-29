package gg.mylittleplanet.skyblock.planet.cmd;

import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.member.event.PlanetMemberRemoveEvent;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingsGUI;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetDataUpdateEvent;
import gg.mylittleplanet.skyblock.planet.world.PlanetWorldManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.deferred_messages.DeferredMessage;
import gg.mylittleplanet.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bson.types.ObjectId;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@UtilityClass
public class PlanetCmdUtils {
    private static final PlanetWorldManager PLANET_WORLD_MANAGER = INSTANCE.getPlanetWorldManager();
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerDeferredMessagesManager DEFERRED_MESSAGES_MANAGER = INSTANCE.getPlayerDeferredMessagesManager();

    public static void notifyMembers(
            @NotNull Set<UUID> members,
            @Nullable UUID callerId,
            @NotNull Component msg,
            @Nullable String sound
    ) {
        members.stream()
                .filter(uuid -> !uuid.equals(callerId))
                .map(Bukkit::getPlayer)
                .filter(onlineMember -> onlineMember != null && onlineMember.isOnline())
                .forEach(onlineMember -> {
                    onlineMember.sendMessage(msg);
                    if (sound != null)
                        SOUNDS.get(sound).play(onlineMember);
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
        planetData.getMembers().keySet().removeIf(member -> member.equals(playerId));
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

    // if the player is on the planet, teleport him to the spawn world
    public static void teleportPlayerAwayFromPlanet(UUID targetId, UUID planetId) {
        final @Nullable Player player = Bukkit.getPlayer(targetId);
        if (player == null) return;

        if (PLANET_WORLD_MANAGER.isPlanetWorld(planetId, player.getWorld().getName())) {
            final World spawnWorld = Bukkit.getWorld(WorldManagerConfig.SPAWN_WORLD_NAME.get());
            player.teleportAsync(spawnWorld.getSpawnLocation());
        }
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
