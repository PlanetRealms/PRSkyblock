package gg.mylittleplanet.skyblock.planet.cmd.sub.tag;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.tag.RemotePlanetPlayerSetPlanetTagEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.message_queue.RemoteEventBus;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.PlanetUtils.addDeferredMessageToOfflineMembers;
import static gg.mylittleplanet.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

public class PlanetTagRemoveCmdExecutor extends PlanetCommandExecutor {
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final UUID playerId = sender.getUniqueId();
        final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-remove-tag"))
            return;

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-tag-remove", 1500))
            return;

        final RemotePlanetData remotePlanetData = REMOTE_PLANET_MANAGER.getPlanetDataByPlanetId(planetId, false);
        if (remotePlanetData == null) {
            sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.get()));
            INSTANCE.getSounds().get("planet-not-created").play(sender);
            return;
        }

        if (!PlanetMemberPermissionCheck.passPermissionCheck(
                sender,
                remotePlanetData,
                PlanetMemberSettingImpl.PLANET_TAG_MANAGE
        )) return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx ->
                PLANET_MANAGER.runActionLocalOrRemoteSync(
                        "planet_tag_remove",
                        sender,
                        planetId,
                        planetInstance ->
                                this.postTagRemoveEvent(planetId, playerId, INSTANCE.getServerId()),
                        (server, remotePlanetData1) ->
                                this.postTagRemoveEvent(planetId, playerId, server),
                        () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-remove-tag", 5000)
                )
        ));
    }

    private void postTagRemoveEvent(UUID planetId, UUID playerId, String server) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        final var localEventBus = INSTANCE.getLocalEventBus();

        final var event = new RemotePlanetPlayerSetPlanetTagEvent(planetId, playerId, null, server);

        localEventBus.post(event);
        remoteEventBus.post(event);

        notifyEveryoneAboutTagRemove(
                event.getPlayerId(),
                planetId,
                planetData.getMembersUUIDs(true)
        );
    }

    private void notifyEveryoneAboutTagRemove(
            @NotNull UUID senderId,
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members
    ) {
        playerManager.sendSoundToProxyPlayers(
                Set.of(senderId),
                sounds.get("planet-tag-remove")
        );
        playerManager.sendMessageToProxyPlayers(
                Set.of(senderId),
                ColorUtils.color(MLPMessages.PLANET_TAG_REMOVE.get())
        );
        notifyMembersAboutTagRemove(
                senderId,
                planetId,
                members
        );
    }

    private void notifyMembersAboutTagRemove(
            @NotNull UUID senderId,
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members
    ) {
        final Component message = ColorUtils.color(MLPMessages.PLANET_TAG_REMOVE_NOTIFY_MEMBERS.get());

        final String soundName = "planet-tag-remove-notify-members";
        notifyAllOnlineMembers(
                members,
                senderId,
                message,
                sounds.get(soundName)
        );
        addDeferredMessageToOfflineMembers(
                members,
                message,
                soundName,
                null,
                "planet_tag_remove",
                Map.of(
                        "planetId", planetId.toString()
                )
        );
    }
}
