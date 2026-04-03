package gg.mylittleplanet.skyblock.planet.cmd.admin.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import gg.mylittleplanet.skyblock.planet.remote.event.player.tag.RemotePlanetPlayerSetPlanetTagEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.message_queue.RemoteEventBus;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME messages (and deferred) for the planet owner and members
public class AdminPlanetTagSetCmdExecutor extends PlanetCommandExecutor {
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final String tag = args.getUnchecked(1);

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID targetId = PLAYER_MANAGER.getPlayerIdByName(targetName);

            if (targetId == null) {
                sender.sendMessage(ColorUtils.color(MLPMessages.UNKNOWN_PLAYER.get()));
                SOUNDS.get("unknown-player").play(sender);
                return;
            }

            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(targetId);

            PLANET_MANAGER.runActionLocalOrRemoteSync(
                    "admin_planet_set_tag",
                    sender,
                    planetId,
                    planet -> postSetTagEvent(planetId, sender.getUniqueId(), tag, INSTANCE.getServerId()),
                    (server, remotePlanetData) -> postSetTagEvent(planetId, sender.getUniqueId(), tag, server),
                    () -> {
                        sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.get()));
                        SOUNDS.get("planet-not-created").play(sender);
                    }
            );

            SOUNDS.get("admin-planet-tag-set").play(sender);
            sender.sendMessage(ColorUtils.color(
                    MLPMessages.ADMIN_PLANET_TAG_SET.get(),
                    Placeholder.parsed("player", targetName),
                    Placeholder.parsed("tag", tag)
            ));
        }));
    }

    private void postSetTagEvent(UUID planetId, UUID playerId, String tag, String server) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        final var localEventBus = INSTANCE.getLocalEventBus();
        final var event = new RemotePlanetPlayerSetPlanetTagEvent(planetId, playerId, tag, server);
        localEventBus.post(event);
        remoteEventBus.post(event);
    }
}