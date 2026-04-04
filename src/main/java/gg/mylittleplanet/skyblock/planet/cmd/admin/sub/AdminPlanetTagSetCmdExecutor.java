package gg.mylittleplanet.skyblock.planet.cmd.admin.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import gg.mylittleplanet.skyblock.planet.remote.event.tag.RemotePlanetSetPlanetTagEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import gg.mylittleplanet.toolkit.message_queue.RemoteEventBus;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.PlanetUtils.addDeferredMessageToOfflineMembers;
import static gg.mylittleplanet.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

public class AdminPlanetTagSetCmdExecutor extends PlanetCommandExecutor {
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerDeferredMessagesManager DEFERRED_MESSAGES_MANAGER = INSTANCE.getPlayerDeferredMessagesManager();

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
                    planet -> this.postSetTagEvent(
                            planetId,
                            planet.getPlanetData().getMembersUUIDs(true),
                            sender,
                            targetName,
                            tag,
                            INSTANCE.getServerId()
                    ),
                    (server, remotePlanetData) -> this.postSetTagEvent(
                            planetId,
                            remotePlanetData.getMembersUUIDs(true),
                            sender,
                            targetName,
                            tag,
                            server
                    ),
                    () -> {
                        // FIXME this is incorrect to send to an ADMIN! This is a msg for the player himself on planet actions.
                        //  Different message is needed! Check all usages!
                        sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.get()));
                        SOUNDS.get("planet-not-created").play(sender);
                    }
            );
        }));
    }

    private void postSetTagEvent(UUID planetId, Set<UUID> members, Player sender, String targetName, String tag, String server) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        final var localEventBus = INSTANCE.getLocalEventBus();

        final var event = new RemotePlanetSetPlanetTagEvent(planetId, tag, server);

        localEventBus.post(event);
        remoteEventBus.post(event);

        sender.sendMessage(ColorUtils.color(
                MLPMessages.ADMIN_PLANET_TAG_SET.get(),
                Placeholder.parsed("player", targetName),
                Placeholder.parsed("tag", tag)
        ));
        SOUNDS.get("admin-planet-tag-set").play(sender);

        notifyMembersAboutTagSet(
                planetId,
                tag,
                members
        );
    }

    private void notifyMembersAboutTagSet(
            @NotNull UUID planetId,
            @NotNull String newTag,
            @NotNull Set<@NotNull UUID> members
    ) {
        final Component message = ColorUtils.color(
                MLPMessages.PLANET_TAG_SET_BY_ADMIN.get(),
                Placeholder.parsed("tag", newTag)
        );

        final String soundName = "planet-tag-set-by-admin";
        notifyAllOnlineMembers(
                members,
                null,
                message,
                SOUNDS.get(soundName)
        );
        
        /*
         Keep only the latest deferred remove msg.
         We also don't need to worry if some old member had a deferred message, but he's no longer a member, since
         every member that leaves should have his deferred messages for that planet cleared
        */
        for (UUID memberId : members) {
            DEFERRED_MESSAGES_MANAGER.removeDeferredMessages(
                    memberId,
                    "admin_planet_remove_tag",
                    Map.of(
                            "planetId", planetId.toString()
                    )
            );
        }
        addDeferredMessageToOfflineMembers(
                members,
                message,
                soundName,
                null,
                "admin_planet_set_tag",
                Map.of(
                        "planetId", planetId.toString(),
                        "newTag", newTag
                )
        );
    }
}