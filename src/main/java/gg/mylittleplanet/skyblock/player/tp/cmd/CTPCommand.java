package gg.mylittleplanet.skyblock.player.tp.cmd;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.OnlinePlayerNameArgument;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Normal /tp command same as vanilla implementation but with cross-server support.
 * So it moves players across servers if needed.
 */
@MLPCommand
public class CTPCommand extends UsageCommandTree {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlayerManager remotePlayerManager = INSTANCE.getRemotePlayerManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    public CTPCommand() {
        super("ctp");

        this.withAliases("crossservertp", "cteleport", "crossteleport")
                .then(new OnlinePlayerNameArgument("player", true)
                        .executesPlayer((sender, args) -> {
                            final String targetName = args.getUnchecked(0);
                            final UUID targetId = playerManager.getPlayerIdByName(targetName);
                            final String server = playerManager.getServerByPlayerId(targetId);

                            final MLPPlayer mlpPlayer = this.playerManager.getFromCache(sender.getUniqueId());

                            sender.sendMessage(ColorUtils.color(
                                    MLPMessages.PLAYER_CTP.get(),
                                    Placeholder.parsed("player", targetName)
                            ));
                            sounds.get("player-ctp").play(sender);

                            if (INSTANCE.getServerId().equals(server)) {
                                final var bukkitTarget = Bukkit.getPlayer(targetId);
                                if (bukkitTarget == null) {
                                    ErrorLog.unexpectedError(DebugSourceImpl.PLAYER_TP, sender, "Could not find player " + targetName + " on server " + server + "!");
                                    return;
                                }

                                sender.teleportAsync(bukkitTarget.getLocation(), PlayerTeleportEvent.TeleportCause.COMMAND);
                            } else {
                                remotePlayerManager.teleportToRemotePlayer(server, mlpPlayer, targetId);
                            }
                        })
                )
                .thenNestedWithUsage(
                        new OnlinePlayerNameArgument("player", true),
                        new OnlinePlayerNameArgument("playerTo", true)
                                .executes((sender, args) -> {
                                    final String targetName = args.getUnchecked(0);
                                    final String targetToName = args.getUnchecked(1);

                                    final UUID targetId = playerManager.getPlayerIdByName(targetName);
                                    final UUID targetToId = playerManager.getPlayerIdByName(targetToName);
                                    final String server = playerManager.getServerByPlayerId(targetId);

                                    sender.sendMessage(ColorUtils.color(
                                            MLPMessages.PLAYER_CTP_OTHER.get(),
                                            Placeholder.parsed("player", targetName),
                                            Placeholder.parsed("target", targetToName)
                                    ));
                                    if (sender instanceof Player pSender)
                                        sounds.get("player-ctp").play(pSender);

                                    if (INSTANCE.getServerId().equals(server)) {
                                        final var bukkitTarget = Bukkit.getPlayer(targetId);
                                        if (bukkitTarget == null) {
                                            ErrorLog.unexpectedError(DebugSourceImpl.PLAYER_TP, sender, "Could not find player " + targetName + " on server " + server + "!");
                                            return;
                                        }

                                        final var bukkitTargetTo = Bukkit.getPlayer(targetToId);
                                        if (bukkitTargetTo != null) {
                                            bukkitTarget.teleportAsync(bukkitTargetTo.getLocation(), PlayerTeleportEvent.TeleportCause.COMMAND);
                                        } else {
                                            final var targetServer = playerManager.getServerByPlayerId(targetToId);
                                            // FIXME add support for remote players
//                                            remotePlayerManager.teleportToRemotePlayer(
//                                                    targetServer,
//                                                    targetId,
//                                                    targetToId
//                                            );
                                        }
                                    } else {
                                        // FIXME add support for remote players
//                                        remotePlayerManager.teleportToRemotePlayer(
//                                                server,
//                                                targetId,
//                                                targetToId
//                                        );
                                    }
                                })
                );
    }
}
