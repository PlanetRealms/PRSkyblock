package gg.mylittleplanet.skyblock.planet.cmd.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commandapi.executors.PlayerCommandExecutor;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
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
        final MLPPlayer player = PLAYER_MANAGER.getFromCache(playerId);

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-tag", 1500))
            return;

        // FIXME add to config
        SOUNDS.get("planet-tag-prompt").play(sender);
        new ChatCallback<>(Parser.STRING, sender)
                .onCondition(str -> {
                            boolean tagAlreadyUsed = PLANET_DATA_MANAGER.getPlanetIdToTag().values().stream()
                                    .anyMatch(tag -> tag != null && tag.equalsIgnoreCase(str));
                            if (tagAlreadyUsed) {
                                // FIXME add to config
                                SOUNDS.get("planet-tag-already-exists").play(sender);
                                // FIXME add to config
                                sender.sendMessage(ColorUtils.color(
                                        MLPMessages.PLANET_TAG_ALREADY_EXISTS.get(),
                                        Placeholder.parsed("home_name", str)
                                ));
                            }
                            return !tagAlreadyUsed;
                        }
                )
                .onCancel(() -> {
                    // FIXME add to config
                    SOUNDS.get("planet-tag-cancel").play(sender);
                    // FIXME add to config
                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_TAG_CANCEL.get()));
                })
                .onSuccess(str -> {
                    // FIXME add to config
                    SOUNDS.get("planet-tag-success").play(sender);
                    // FIXME add to config
                    sender.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_TAG_SUCCESS.get(),
                            Placeholder.parsed("tag", str)
                    ));
                    // FIXME will need a way to set the tag remotely.
                    //  (The planet will be loaded somewhere though. If not just throw an unexpected error)
                    TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx ->
                            // FIXME use planetId not playerId!!
                            this.setPlanetTag(sender, playerId, str)
                    ));
                })
                .display();
    }

    // FIXME finish
    private void setPlanetTag(Player sender, UUID planetId, String tag) {
        PLANET_MANAGER.runActionLocalOrRemoteSync(
                "planet_set_tag_cmd",
                sender,
                planetId,
                planet -> {

                },
                (server, remotePlanetData) -> {},
                // FIXME add cooldown for planet not created
                () -> {}
        );
    }
}
