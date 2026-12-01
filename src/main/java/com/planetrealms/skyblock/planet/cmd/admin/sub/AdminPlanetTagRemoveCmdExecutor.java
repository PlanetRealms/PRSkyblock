package com.planetrealms.skyblock.planet.cmd.admin.sub;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

public class AdminPlanetTagRemoveCmdExecutor extends PlanetCommandExecutor {
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final PlayerDeferredMessagesManager DEFERRED_MESSAGES_MANAGER = INSTANCE.getPlayerDeferredMessagesManager();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final String targetName = args.getUnchecked(0);

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID targetId = PLAYER_MANAGER.getPlayerIdByName(targetName);

            if (targetId == null) {
                sender.sendMessage(ColorUtils.color(PRMessages.UNKNOWN_PLAYER.get()));
                SOUNDS.get("unknown-player").play(sender);
                return;
            }

            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(targetId);

            final String planetTag = PLANET_DATA_MANAGER.getPlanetTagByPlanetId(planetId);
            if (planetTag == null) {
                sender.sendMessage(ColorUtils.color(
                        PRMessages.ADMIN_PLANET_TAG_REMOVE_NO_TAG.get(),
                        Placeholder.parsed("player", targetName)
                ));
                SOUNDS.get("admin-planet-tag-remove-no-tag").play(sender);
                return;
            }

            PLANET_MANAGER.runActionLocalOrRemoteSync(
                    "admin_planet_remove_tag",
                    sender,
                    planetId,
                    planet -> this.postRemoveTagEvent(
                            planetId,
                            planet.getPlanetData().getMembersUUIDs(true),
                            planetTag,
                            sender,
                            targetName,
                            INSTANCE.getServerId()
                    ),
                    (server, remotePlanetData) -> this.postRemoveTagEvent(
                            planetId,
                            remotePlanetData.getMembersUUIDs(true),
                            planetTag,
                            sender,
                            targetName,
                            server
                    ),
                    () -> {},
                    false
            );
        }));
    }

    private void postRemoveTagEvent(UUID planetId, Set<UUID> members, String planetTag, Player sender, String targetName, String server) {
        INSTANCE.getPlanetTagService().setTag(
                planetId,
                null,
                server
        ).thenAccept(success -> {
            if (!Boolean.TRUE.equals(success))
                return;

            TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, _ -> {
                sender.sendMessage(ColorUtils.color(
                        PRMessages.ADMIN_PLANET_TAG_REMOVE.get(),
                        Placeholder.parsed("player", targetName),
                        Placeholder.parsed("tag", planetTag)
                ));
                SOUNDS.get("admin-planet-tag-remove").play(sender);
                notifyMembersAboutTagRemove(
                        planetId,
                        members
                );
            }));
        });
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
        DEFERRED_MESSAGES_MANAGER.addDeferredMessageToOfflineMembers(
                planetId,
                members,
                message,
                soundName,
                null,
                "admin_planet_remove_tag",
                Map.of()
        );
    }
}