package com.planetrealms.skyblock.planet.cmd.admin.sub;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.PlanetUtils.addDeferredMessageToOfflineMembers;
import static com.planetrealms.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

public class AdminPlanetTagRemoveLinkCmdExecutor extends PlanetCommandExecutor {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();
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
                sender.sendMessage(ColorUtils.color(PRMessages.ADMIN_PLANET_TAG_REMOVE_LINK_EMPTY.get()));
                SOUNDS.get("admin-planet-tag-remove-link-empty").play(sender);
                return;
            }

            final List<CompletableFuture<Boolean>> pendingRemovals = new ArrayList<>();
            for (UUID planetId : planetUuids) {
                if (PLANET_DATA_MANAGER.getPlanetTagByPlanetId(planetId) == null)
                    continue;

                PLANET_MANAGER.runActionLocalOrRemoteSync(
                        "admin_planet_remove_tag",
                        sender,
                        planetId,
                        planet -> this.postRemoveTagEvent(
                                planetId,
                                planet.getPlanetData().getMembersUUIDs(true),
                                INSTANCE.getServerId(),
                                pendingRemovals
                        ),
                        (server, remotePlanetData) -> this.postRemoveTagEvent(
                                planetId,
                                remotePlanetData.getMembersUUIDs(true),
                                server,
                                pendingRemovals
                        ),
                        () -> {},
                        false
                );
            }

            CompletableFuture.allOf(pendingRemovals.toArray(CompletableFuture[]::new))
                    .thenRun(() -> {
                        final long successfulRemovals = pendingRemovals.stream()
                                .filter(future -> Boolean.TRUE.equals(future.getNow(false)))
                                .count();
                        final long failedRemovals = planetUuids.size() - successfulRemovals;
                        TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, _ -> {
                            sender.sendMessage(ColorUtils.color(
                                    PRMessages.ADMIN_PLANET_TAG_REMOVE_LINK.get(),
                                    Placeholder.parsed("successful_count", String.valueOf(successfulRemovals)),
                                    Placeholder.parsed("failed_count", String.valueOf(failedRemovals))
                            ));
                            SOUNDS.get("admin-planet-tag-remove-link").play(sender);
                        }));
                    });
        }));
    }

    private void postRemoveTagEvent(
            UUID planetId,
            Set<UUID> members,
            String server,
            List<CompletableFuture<Boolean>> pendingRemovals
    ) {
        pendingRemovals.add(
                INSTANCE.getPlanetTagService().setTag(
                        planetId,
                        null,
                        server
                ).handle((success, error) -> {
                    if (!Boolean.TRUE.equals(success))
                        return false;

                    TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, _ ->
                            notifyMembersAboutTagRemove(
                                    planetId,
                                    members
                            )
                    ));
                    return true;
                })
        );
    }

    private void notifyMembersAboutTagRemove(
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members
    ) {
        final Component message = ColorUtils.color(PRMessages.PLANET_TAG_REMOVED_BY_ADMIN.get());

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