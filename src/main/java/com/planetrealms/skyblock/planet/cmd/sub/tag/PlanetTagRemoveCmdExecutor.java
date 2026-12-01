package com.planetrealms.skyblock.planet.cmd.sub.tag;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

public class PlanetTagRemoveCmdExecutor extends PlanetCommandExecutor {
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final PlayerDeferredMessagesManager DEFERRED_MESSAGES_MANAGER = INSTANCE.getPlayerDeferredMessagesManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();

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
            sender.sendMessage(ColorUtils.color(PRMessages.PLANET_NOT_CREATED.get()));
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
                        planetInstance -> this.postTagRemoveEvent(
                                planetId,
                                planetInstance.getPlanetData().getMembersUUIDs(true),
                                sender,
                                INSTANCE.getServerId()
                        ),
                        (server, remotePlanetData1) -> this.postTagRemoveEvent(
                                planetId,
                                remotePlanetData1.getMembersUUIDs(true),
                                sender,
                                server
                        ),
                        () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-remove-tag", 5000),
                        true
                )
        ));
    }

    private void postTagRemoveEvent(UUID planetId, Set<UUID> members, Player sender, String server) {
        INSTANCE.getPlanetTagService().setTag(
                planetId,
                null,
                server
        ).thenAccept(success -> {
            if (!Boolean.TRUE.equals(success))
                return;

            TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, _ ->
                    notifyEveryoneAboutTagRemove(
                            sender,
                            planetId,
                            members
                    )
            ));
        });
    }

    private void notifyEveryoneAboutTagRemove(
            @NotNull Player sender,
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members
    ) {
        sender.sendMessage(ColorUtils.color(PRMessages.PLANET_TAG_REMOVE.get()));
        SOUNDS.get("planet-tag-remove").play(sender);

        notifyMembersAboutTagRemove(
                sender.getUniqueId(),
                planetId,
                members
        );
    }

    private void notifyMembersAboutTagRemove(
            @NotNull UUID senderId,
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members
    ) {
        final Component message = ColorUtils.color(PRMessages.PLANET_TAG_REMOVE_NOTIFY_MEMBERS.get());

        final String soundName = "planet-tag-remove-notify-members";
        notifyAllOnlineMembers(
                members,
                senderId,
                message,
                SOUNDS.get(soundName)
        );
        DEFERRED_MESSAGES_MANAGER.addDeferredMessageToOfflineMembers(
                planetId,
                members,
                message,
                soundName,
                null,
                "planet_tag_remove",
                Map.of()
        );
    }
}
