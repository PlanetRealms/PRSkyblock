package com.planetrealms.skyblock.cmd.impl;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.communication.player.connection.PlayerRedirectRequest;
import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import com.planetrealms.skyblock.player.remote.RemotePlayerManager;
import com.planetrealms.skyblock.player.tp.PlayerTeleportManager;
import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class TPOfflineCommand extends PaperUsageCommandTree {
    private final BackendRequestExecutor requestExecutor = INSTANCE.getBackendRequestExecutor();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PRSounds sounds = INSTANCE.getSounds();
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();
    private final RemotePlayerManager remotePlayerManager = INSTANCE.getRemotePlayerManager();

    public TPOfflineCommand() {
        super("tpoffline");

        this.withPermission("pr.admin.command.tpoffline")
                .withAliases("tpo")
                .then(new KnownPlayerNameArgument("player", false)
                        .executesPlayer((sender, args) -> {
                            final String targetName = args.getUnchecked(0);
                            final UUID targetId = playerManager.getPlayerIdByName(targetName);

                            if (playerManager.isOnline(targetId)) {
                                sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_TPOFFLINE_ONLINE.get()));
                                sounds.get("player-tpoffline-online").play(sender);
                                return;
                            }

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final PRPlayer playerData = playerManager.get(targetId, false);
                                if (playerData == null) {
                                    sender.sendMessage(ColorUtils.color(PRMessages.UNKNOWN_PLAYER.get()));
                                    sounds.get("unknown-player").play(sender);
                                    return;
                                }

                                final ProtocolServerType serverType = playerData.getLastServerType();
                                if (serverType == null || !playerData.getLastSeenLocations().containsKey(serverType)) {
                                    sender.sendMessage(ColorUtils.color(
                                            PRMessages.PLAYER_TPOFFLINE_NO_LOCATION.get(),
                                            Placeholder.parsed("player", targetName)
                                    ));
                                    sounds.get("player-tpoffline-no-location").play(sender);
                                    return;
                                }

                                final LocationData lastLoc = playerData.getLastSeenLocations().get(serverType);
                                // If it's a planet destination, then the method below will handle the planet loading and forwarding.
                                if (serverType != ProtocolServerType.PLANETS && serverType != INSTANCE.getServerType()) {
                                    this.requestExecutor.requestProxy(
                                                    new PlayerRedirectRequest(sender.getUniqueId(), serverType, false)
                                            )
                                            .thenAccept(server -> {
                                                if (server == null) {
                                                    DEBUG_LOGGER.error(
                                                            DebugSourceImpl.PLAYER_TP,
                                                            sender,
                                                            "Unable to find an available server for teleporting."
                                                    );
                                                    return;
                                                }

                                                this.sendMsg(sender, targetName);
                                                this.remotePlayerManager.teleportToRemoteLocation(sender.getUniqueId(), server, lastLoc);
                                            })
                                            .exceptionally(throwable -> {
                                                DEBUG_LOGGER.error(
                                                        DebugSourceImpl.PLAYER_TP,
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
                                            DEBUG_LOGGER.error(
                                                    DebugSourceImpl.PLAYER_TP,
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
                PRMessages.PLAYER_TPOFFLINE_SENDER.get(),
                Placeholder.parsed("player", targetName)
        ));
    }
}
