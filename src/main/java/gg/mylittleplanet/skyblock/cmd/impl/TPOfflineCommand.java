package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.event.player.connection.UpstreamPlayerRedirectRequestEvent;
import gg.mylittleplanet.protocol.location.LocationData;
import gg.mylittleplanet.protocol.server.ProtocolServerType;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerManager;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class TPOfflineCommand extends PaperUsageCommandTree {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final MLPSounds sounds = INSTANCE.getSounds();
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();
    private final RemotePlayerManager remotePlayerManager = INSTANCE.getRemotePlayerManager();

    public TPOfflineCommand() {
        super("tpoffline");

        this.withPermission("mlp.admin.command.tpoffline")
                .withAliases("tpo")
                .then(new KnownPlayerNameArgument("player", false)
                        .executesPlayer((sender, args) -> {
                            final String targetName = args.getUnchecked(0);
                            final UUID targetId = playerManager.getPlayerIdByName(targetName);

                            if (playerManager.isOnline(targetId)) {
                                sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_TPOFFLINE_ONLINE.get()));
                                sounds.get("player-tpoffline-online").play(sender);
                                return;
                            }

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final MLPPlayer playerData = playerManager.get(targetId, false);
                                if (playerData == null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.UNKNOWN_PLAYER.get()));
                                    sounds.get("unknown-player").play(sender);
                                    return;
                                }

                                final ProtocolServerType serverType = playerData.getLastServerType();
                                if (serverType == null || !playerData.getLastSeenLocations().containsKey(serverType)) {
                                    sender.sendMessage(ColorUtils.color(
                                            MLPMessages.PLAYER_TPOFFLINE_NO_LOCATION.get(),
                                            Placeholder.parsed("player", targetName)
                                    ));
                                    sounds.get("player-tpoffline-no-location").play(sender);
                                    return;
                                }

                                final LocationData lastLoc = playerData.getLastSeenLocations().get(serverType);
                                // If it's a planet destination, then the method below will handle the planet loading and forwarding.
                                if (serverType != ProtocolServerType.PLANETS && serverType != INSTANCE.getServerType()) {
                                    INSTANCE.getProxyEventBus().postToUpstreamAndWaitForResponse(
                                                    new UpstreamPlayerRedirectRequestEvent(sender.getUniqueId(), serverType, false)
                                            )
                                            .thenAccept(server -> {
                                                if (server == null) {
                                                    ErrorLog.unexpectedError(
                                                            DebugSourceImpl.OFFLINE_PLAYER_TP,
                                                            sender,
                                                            "Unable to find an available server for teleporting."
                                                    );
                                                    return;
                                                }

                                                this.sendMsg(sender, targetName);
                                                this.remotePlayerManager.teleportToRemoteLocation(sender.getUniqueId(), server, lastLoc);
                                            })
                                            .exceptionally(throwable -> {
                                                ErrorLog.unexpectedError(
                                                        DebugSourceImpl.OFFLINE_PLAYER_TP,
                                                        sender,
                                                        "Unable to teleport player to an offline player",
                                                        throwable
                                                );
                                                return null;
                                            });
                                }

                                teleportManager.teleportSafelyAsync(sender, lastLoc, true)
                                        .thenAccept(result -> {
                                            // error logging is already handled in the method
                                            if (!result) return;

                                            this.sendMsg(sender, targetName);
                                        })
                                        .exceptionally(ex -> {
                                            ErrorLog.unexpectedError(
                                                    DebugSourceImpl.OFFLINE_PLAYER_TP,
                                                    sender,
                                                    "Failed exceptionally to teleport to offline player " + targetName + " at " + lastLoc,
                                                    ex
                                            );
                                            return null;
                                        });
                            }));
                        })
                );
    }

    private void sendMsg(Player sender, String targetName) {
        sender.sendMessage(ColorUtils.color(
                MLPMessages.PLAYER_TPOFFLINE_SENDER.get(),
                Placeholder.parsed("player", targetName)
        ));
    }
}
