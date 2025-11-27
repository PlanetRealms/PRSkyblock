package gg.mylittleplanet.skyblock.planet.cmd.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commandapi.executors.PlayerCommandExecutor;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.tag.PlanetTagConfig;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.callback.AbstractCallback.Parser;
import gg.mylittleplanet.toolkit.callback.ChatCallback;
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
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.addDeferredMessageToOfflineMembers;

public class PlanetTagCmdExecutor implements PlayerCommandExecutor {
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();

    @Override
    public void run(Player sender, CommandArguments args) {
        final UUID playerId = sender.getUniqueId();

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-set-tag"))
            return;

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-tag", 1500))
            return;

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

                            final boolean tagAlreadyUsed = PLANET_DATA_MANAGER.getPlanetIdToTag()
                                    .values()
                                    .stream()
                                    .anyMatch(tag -> tag != null && tag.equalsIgnoreCase(str));
                            if (tagAlreadyUsed) {
                                SOUNDS.get("planet-tag-already-exists").play(sender);
                                sender.sendMessage(ColorUtils.color(
                                        MLPMessages.PLANET_TAG_ALREADY_EXISTS.get(),
                                        Placeholder.parsed("tag", str)
                                ));
                            }
                            return !tagAlreadyUsed;
                        }
                )
                .onCancel(() -> {
                    SOUNDS.get("planet-tag-cancel").play(sender);
                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_TAG_CANCEL.get()));
                })
                .onSuccess(str -> {
                    final String tag = ColorUtils.stripColor(str);
                    final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);
                    TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx ->
                            this.setPlanetTag(sender, planetId, tag)
                    ));
                })
                .display();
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
                    REMOTE_PLANET_MANAGER.setRemotePlanetTag(server, planetId, sender.getUniqueId(), tag);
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

    public static void notifyMembersAboutTagSet(
            @NotNull UUID senderId,
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members,
            @NotNull String tag
    ) {
        final Component message = ColorUtils.color(
                MLPMessages.PLANET_TAG_SUCCESS_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("tag", tag)
        );

        final String soundName = "planet-tag-success-notify-members";
        PlanetCmdUtils.notifyMembers(
                members,
                senderId,
                message,
                soundName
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
}
