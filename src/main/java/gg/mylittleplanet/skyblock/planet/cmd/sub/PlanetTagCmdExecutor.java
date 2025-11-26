package gg.mylittleplanet.skyblock.planet.cmd.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commandapi.executors.PlayerCommandExecutor;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.callback.AbstractCallback.Parser;
import gg.mylittleplanet.toolkit.callback.ChatCallback;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetTagCmdExecutor implements PlayerCommandExecutor {
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();

    @Override
    public void run(Player sender, CommandArguments args) {
        final UUID playerId = sender.getUniqueId();

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-tag", 1500))
            return;

        // FIXME add to config
        SOUNDS.get("planet-tag-prompt").play(sender);
        // FIXME add msg

        new ChatCallback<>(Parser.STRING, sender)
                .onCondition(str -> {
                            boolean tagAlreadyUsed = PLANET_DATA_MANAGER.getPlanetIdToTag().values().stream()
                                    .anyMatch(tag -> tag != null && tag.equalsIgnoreCase(str));
                            if (tagAlreadyUsed) {
                                SOUNDS.get("planet-tag-already-exists").play(sender);
                                sender.sendMessage(ColorUtils.color(
                                        MLPMessages.PLANET_TAG_ALREADY_EXISTS.get(),
                                        Placeholder.parsed("home_name", str)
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
                    final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);
                    TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx ->
                            this.setPlanetTag(sender, planetId, str)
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
                    SOUNDS.get("planet-tag-success").play(sender);
                    sender.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_TAG_SUCCESS.get(),
                            Placeholder.parsed("tag", tag)
                    ));
                    planet.getPlanetData().setPlanetTag(tag);
                },
                (server, remotePlanetData) -> {},
                // FIXME add cooldown for planet not created
                () -> {}
        );
    }
}
