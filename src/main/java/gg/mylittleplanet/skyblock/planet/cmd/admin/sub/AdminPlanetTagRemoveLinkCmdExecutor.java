package gg.mylittleplanet.skyblock.planet.cmd.admin.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.event.tag.RemotePlanetSetPlanetTagEvent;
import gg.mylittleplanet.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import gg.mylittleplanet.toolkit.message_queue.RemoteEventBus;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.PlanetUtils.addDeferredMessageToOfflineMembers;
import static gg.mylittleplanet.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

public class AdminPlanetTagRemoveLinkCmdExecutor extends PlanetCommandExecutor {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final PlayerDeferredMessagesManager DEFERRED_MESSAGES_MANAGER = INSTANCE.getPlayerDeferredMessagesManager();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final String linkContent = args.getUnchecked(0);
        assert linkContent != null;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final List<UUID> planetUuids = Arrays.stream(linkContent.split("\n"))
                    .map(String::trim)
                    .filter(line -> !line.isBlank())
                    .map(line -> {
                        try {
                            return UUID.fromString(line);
                        } catch (IllegalArgumentException e) {
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .toList();

            if (planetUuids.isEmpty()) {
                sender.sendMessage(ColorUtils.color(MLPMessages.ADMIN_PLANET_TAG_REMOVE_LINK_EMPTY.get()));
                SOUNDS.get("admin-planet-tag-remove-link-empty").play(sender);
                return;
            }

            final AtomicInteger successfulRemovals = new AtomicInteger(0);
            final AtomicInteger failedRemovals = new AtomicInteger(0);
            for (UUID planetId : planetUuids) {
                final String planetTag = PLANET_DATA_MANAGER.getPlanetTagByPlanetId(planetId);
                if (planetTag == null) {
                    failedRemovals.incrementAndGet();
                    continue;
                }

                PLANET_MANAGER.runActionLocalOrRemoteSync(
                        "admin_planet_remove_tag",
                        sender,
                        planetId,
                        planet -> this.postRemoveTagEvent(
                                planetId,
                                planet.getPlanetData().getMembersUUIDs(true),
                                INSTANCE.getServerId(),
                                successfulRemovals
                        ),
                        (server, remotePlanetData) -> this.postRemoveTagEvent(
                                planetId,
                                remotePlanetData.getMembersUUIDs(true),
                                server,
                                successfulRemovals
                        ),
                        () -> {
                            failedRemovals.incrementAndGet();
                            // FIXME change msg to he doesn't have planet, not ME!
                            sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.get()));
                            SOUNDS.get("planet-not-created").play(sender);
                        }
                );
            }

            final int missedAttempts = planetUuids.size() - (successfulRemovals.get() + failedRemovals.get());
            sender.sendMessage(ColorUtils.color(
                    MLPMessages.ADMIN_PLANET_TAG_REMOVE_LINK.get(),
                    Placeholder.parsed("successful_count", String.valueOf(successfulRemovals.get())),
                    Placeholder.parsed("failed_count", String.valueOf(failedRemovals.get() + missedAttempts))
            ));
            SOUNDS.get("admin-planet-tag-remove-link").play(sender);
        }));
    }

    private void postRemoveTagEvent(UUID planetId, Set<UUID> members, String server, AtomicInteger successfulRemovals) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        final var localEventBus = INSTANCE.getLocalEventBus();

        final var event = new RemotePlanetSetPlanetTagEvent(planetId, null, server);

        localEventBus.post(event);
        remoteEventBus.post(event);

        successfulRemovals.incrementAndGet();

        notifyMembersAboutTagRemove(
                planetId,
                members
        );
    }

    private void notifyMembersAboutTagRemove(
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members
    ) {
        final Component message = ColorUtils.color(MLPMessages.PLANET_TAG_REMOVED_BY_ADMIN.get());

        final String soundName = "planet-tag-removed-by-admin";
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
                "admin_planet_remove_tag",
                Map.of(
                        "planetId", planetId.toString()
                )
        );
    }
}