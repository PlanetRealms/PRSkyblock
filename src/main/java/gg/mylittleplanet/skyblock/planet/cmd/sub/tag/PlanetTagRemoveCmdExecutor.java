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
import gg.mylittleplanet.skyblock.planet.remote.event.player.tag.RemotePlanetPlayerRemovePlanetTagEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.message_queue.RemoteEventBus;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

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

        final var event = new RemotePlanetPlayerRemovePlanetTagEvent(planetId, playerId, server);

        localEventBus.post(event);
        remoteEventBus.post(event);
    }
}
