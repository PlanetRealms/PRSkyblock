package gg.mylittleplanet.skyblock.planet.cmd.sub.tag;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.tag.RemotePlanetPlayerSetPlanetTagEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.tag.RemotePlanetPlayerStealPlanetTagEvent;
import gg.mylittleplanet.skyblock.planet.tag.PlanetTagConfig;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.callback.AbstractCallback.Parser;
import gg.mylittleplanet.toolkit.callback.ChatCallback;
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
import java.util.concurrent.atomic.AtomicBoolean;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.addDeferredMessageToOfflineMembers;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.notifyAllOnlineMembers;

public class PlanetTagCmdExecutor extends PlanetCommandExecutor {
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final UUID playerId = sender.getUniqueId();
        final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-set-tag"))
            return;

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-tag-set", 1500))
            return;

        // should already be loaded so no need to force load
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

        SOUNDS.get("planet-tag-prompt").play(sender);
        sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_TAG_PROMPT.get()));

        new ChatCallback<>(Parser.STRING, sender)
                .onCondition(str -> {
                            if (str.length() > PlanetTagConfig.MAX_LENGTH.get() || str.length() < PlanetTagConfig.MIN_LENGTH.get()) {
                                SOUNDS.get("planet-tag-invalid-length").play(sender);
                                sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_TAG_INVALID_LENGTH.get()));
                                return false;
                            }

                            for (char c : str.toCharArray()) {
                                if (PlanetTagConfig.ALLOWED_CHARACTERS.get().indexOf(c) == -1) {
                                    SOUNDS.get("planet-tag-invalid-characters").play(sender);
                                    sender.sendMessage(ColorUtils.color(
                                            MLPMessages.PLANET_TAG_INVALID_CHARACTERS.get(),
                                            Placeholder.parsed("allowed_characters", PlanetTagConfig.ALLOWED_CHARACTERS.get())
                                    ));
                                    return false;
                                }
                            }

                            if (PlanetTagConfig.BANNED_TAGS_REGEX.get().stream()
                                    .anyMatch(pattern -> pattern.matcher(str).matches())) {
                                SOUNDS.get("planet-tag-banned").play(sender);
                                sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_TAG_BANNED.get()));
                                return false;
                            }


                            for (Map.Entry<UUID, String> tagEntry : PLANET_DATA_MANAGER.getPlanetIdToTag().entrySet()) {
                                final String tag = tagEntry.getValue();
                                final UUID tagPlanetId = tagEntry.getKey();

                                if (tag != null && tag.equalsIgnoreCase(str)) {
                                    // Allow reusing own tag
                                    if (tagPlanetId.equals(planetId))
                                        return true;

                                    final AtomicBoolean stoleTag = new AtomicBoolean(false);

                                    // Check when the planet was last active and allow if it's old enough
                                    PLANET_MANAGER.runActionLocalOrRemoteSync(
                                            "planet_tag_steal_check",
                                            sender,
                                            tagPlanetId,
                                            planetInstance -> {
                                                final var planetData = planetInstance.getPlanetData();
                                                if (!this.shouldStealOldPlanetTag(planetData.getLastMemberActivityTimestamp()))
                                                    return;

                                                planetData.setPlanetTag(null);
                                                /*
                                                 technically don't need to notify on other servers
                                                 since if the planet is inactive, no one should be online
                                                 otherwise it wouldn't be inactive.
                                                 So only deferred messages for offline members should be enough.
                                                */
                                                notifyMembersAboutTagSteal(
                                                        tagPlanetId,
                                                        planetData.getMembersUUIDs(true),
                                                        planetId
                                                );
                                                stoleTag.set(true);
                                            },
                                            (server, remotePlanetData1) -> {
                                                if (!this.shouldStealOldPlanetTag(remotePlanetData1.getLastMemberActivityTimestamp()))
                                                    return;
                                                final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                                                remoteEventBus.postToServer(new RemotePlanetPlayerStealPlanetTagEvent(tagPlanetId, playerId, planetId), server);
                                                notifyMembersAboutTagSteal(
                                                        tagPlanetId,
                                                        remotePlanetData1.getMembersUUIDs(true),
                                                        planetId
                                                );

                                                stoleTag.set(true);
                                            },
                                            () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-set-tag", 5000)
                                    );


                                    System.out.println("STOLE TAG = " + stoleTag.get());
                                    if (stoleTag.get())
                                        return true;

                                    SOUNDS.get("planet-tag-already-exists").play(sender);
                                    sender.sendMessage(ColorUtils.color(
                                            MLPMessages.PLANET_TAG_ALREADY_EXISTS.get(),
                                            Placeholder.parsed("tag", str)
                                    ));
                                    return false;
                                }
                            }
                            return true;
                        }
                )
                .onCancel(() -> {
                    SOUNDS.get("planet-tag-cancel").play(sender);
                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_TAG_CANCEL.get()));
                })
                .onSuccess(str -> {
                    final String tag = ColorUtils.stripColor(str);
                    TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx ->
                            this.setPlanetTag(sender, planetId, tag)
                    ));
                })
                .display();
    }

    private boolean shouldStealOldPlanetTag(long lastActivityTimestamp) {
        final long cooldownMillis = PlanetTagConfig.EXPIRY_MILLIS.get();
        final long timeSinceLastActivity = System.currentTimeMillis() - lastActivityTimestamp;
        return timeSinceLastActivity >= cooldownMillis;
    }

    private void setPlanetTag(Player sender, UUID planetId, String tag) {
        PLANET_MANAGER.runActionLocalOrRemoteSync(
                "planet_set_tag_cmd",
                sender,
                planetId,
                planet -> {
                    final var planetData = planet.getPlanetData();
                    planetData.setPlanetTag(tag);
                    notifyEveryoneAboutTagSet(sender, planetId, planetData.getMembersUUIDs(true), tag);
                },
                (server, remotePlanetData) -> {
                    final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                    remoteEventBus.postToServer(new RemotePlanetPlayerSetPlanetTagEvent(planetId, sender.getUniqueId(), tag), server);

                    notifyEveryoneAboutTagSet(sender, planetId, remotePlanetData.getMembersUUIDs(true), tag);
                },
                () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-set-tag", 5000)
        );
    }

    private static void notifyEveryoneAboutTagSet(
            @NotNull Player sender,
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members,
            @NotNull String tag
    ) {
        SOUNDS.get("planet-tag-success").play(sender);
        sender.sendMessage(ColorUtils.color(
                MLPMessages.PLANET_TAG_SUCCESS.get(),
                Placeholder.parsed("tag", tag)
        ));
        notifyMembersAboutTagSet(
                sender.getUniqueId(),
                planetId,
                members,
                tag
        );
    }

    private static void notifyMembersAboutTagSet(
            @NotNull UUID senderId,
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members,
            @NotNull String tag
    ) {
        final Component message = ColorUtils.color(
                MLPMessages.PLANET_TAG_SUCCESS_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("tag", tag),
                Placeholder.parsed("player", PLAYER_MANAGER.getPlayerNameByIdSafe(senderId))
        );

        final String soundName = "planet-tag-success-notify-members";
        notifyAllOnlineMembers(
                members,
                senderId,
                message,
                SOUNDS.get(soundName)
        );
        addDeferredMessageToOfflineMembers(
                members,
                message,
                soundName,
                -1,
                "planet_tag_set",
                Map.of(
                        "tag", tag,
                        "planetId", planetId.toString()
                )
        );
    }

    private static void notifyMembersAboutTagSteal(
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members,
            @NotNull UUID otherPlanetId
    ) {
        final Component message = ColorUtils.color(
                MLPMessages.PLANET_TAG_STOLEN_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("stoler", PLAYER_MANAGER.getPlayerNameByIdSafe(otherPlanetId))
        );

        final String soundName = "planet-tag-stolen-notify-members";
        notifyAllOnlineMembers(
                members,
                null,
                message,
                SOUNDS.get(soundName)
        );
        addDeferredMessageToOfflineMembers(
                members,
                message,
                soundName,
                -1,
                "planet_tag_steal",
                Map.of(
                        "planetId", planetId.toString(),
                        "otherPlanetId", otherPlanetId.toString()
                )
        );
    }
}
