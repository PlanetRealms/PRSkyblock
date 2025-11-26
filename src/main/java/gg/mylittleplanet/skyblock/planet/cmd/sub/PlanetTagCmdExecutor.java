package gg.mylittleplanet.skyblock.planet.cmd.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commandapi.executors.PlayerCommandExecutor;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPConfig;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerWarpEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerData;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.callback.AbstractCallback.Parser;
import gg.mylittleplanet.toolkit.callback.ChatCallback;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.Optional;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetTagCmdExecutor implements PlayerCommandExecutor {
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();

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
                            this.setPlanetTag(playerId, str)
                    ));
                })
                .display();
    }

    private void setPlanetTag(UUID planetId, String tag) {
        final String targetServer = REMOTE_PLANET_MANAGER.getServerByPlanetId(planetId);

        // If the planet is loaded on a remote server, warp to it there
        if (targetServer != null) {
            final RemotePlanetData remotePlanetData = REMOTE_PLANET_MANAGER.getPlanetDataByPlanetId(targetServer, planetId);
            handleRemotePlanetTagSet();
            return;
        }

        if (!MLPConfig.CAN_HOST_PLANETS.get()) {
            final Optional<RemoteServerData> server = SERVER_MANAGER.findHostModeServer(false);
            if (server.isEmpty()) {
                sender.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.get()));
                ErrorLog.unexpectedError("Unable to find an available server for creating a planet.");
                return;
            }

            final String serverId = server.get().serverId();
            FORWARD_REMOTE_PLANET_MANAGER.forwardPlanetLoad(serverId, planetId)
                    .thenAccept(remotePlanetData ->
                            handleRemotePlanetTagSet()
                    );
            return;
        }

        // If the planet is not loaded on a remote server try to see if it's loaded on this server
        // If the planet is not even here it will load it from the database on this server
        PLANET_MANAGER.resolveLocalPlanetInstanceAsync(null, planetId).thenAccept(planet -> {
            if (planet == null) {
                COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-warp", 3000);
                sender.sendMessage(ColorUtils.color(
                        MLPMessages.PLAYER_PLANET_NOT_FOUND.get(),
                        Placeholder.parsed("player", targetName)
                ));
                SOUNDS.get("player-planet-not-found").play(sender);
                return;
            }

            if (handlePlayerWarp(sender, planet, targetName)) {
                final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                remoteEventBus.post(new RemotePlanetPlayerWarpEvent(
                        planetId,
                        sender.getUniqueId(),
                        SERVER_ID
                ));
            }
        }).exceptionally(throwable -> {
            ErrorLog.unexpectedError(sender, "Error while warping to planet", throwable);
            return null;
        });
    }
}
