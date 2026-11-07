package com.planetrealms.skyblock.player.tp.cmd;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.cmd.arg.OnlinePlayerNameArgument;
import com.planetrealms.skyblock.player.remote.RemotePlayerManager;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Normal /tp command same as vanilla implementation but with cross-server support.
 * So it moves players across servers if needed.
 */
@PRCommand
public class CTPCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlayerManager remotePlayerManager = INSTANCE.getRemotePlayerManager();
    private final PRSounds sounds = INSTANCE.getSounds();

    public CTPCommand() {
        super("ctp");

        this.withAliases("crossservertp", "cteleport", "crossteleport", "tp")
                .withPermission("pr.admin.command.ctp")
                .then(new OnlinePlayerNameArgument("player", true)
                        .executesPlayer((sender, args) -> {
                            final String targetName = args.getUnchecked(0);
                            final UUID targetId = playerManager.getPlayerIdByName(targetName);
                            final String server = playerManager.getServerByPlayerId(targetId);

                            sender.sendMessage(ColorUtils.color(
                                    PRMessages.PLAYER_CTP.get(),
                                    Placeholder.parsed("player", targetName)
                            ));
                            sounds.get("player-ctp").play(sender);

                            if (INSTANCE.getServerId().equals(server)) {
                                final var bukkitTarget = Bukkit.getPlayer(targetId);
                                if (bukkitTarget == null) {
                                    DEBUG_LOGGER.error(DebugSourceImpl.PLAYER_TP, sender, "Could not find player " + targetName + " on server " + server + "!");
                                    return;
                                }

                                sender.teleportAsync(bukkitTarget.getLocation(), PlayerTeleportEvent.TeleportCause.COMMAND);
                            } else {
                                remotePlayerManager.teleportToRemotePlayer(sender.getUniqueId(), targetId);
                            }
                        })
                )
                .thenNestedWithUsage(
                        new OnlinePlayerNameArgument("player", true),
                        new OnlinePlayerNameArgument("playerTo", true)
                                .withPermission("pr.admin.command.ctp.other")
                                .executes((sender, args) -> {
                                    final String targetName = args.getUnchecked(0);
                                    final String targetToName = args.getUnchecked(1);

                                    final UUID targetId = playerManager.getPlayerIdByName(targetName);
                                    final UUID targetToId = playerManager.getPlayerIdByName(targetToName);
                                    final String sourceServer = playerManager.getServerByPlayerId(targetId);

                                    sender.sendMessage(ColorUtils.color(
                                            PRMessages.PLAYER_CTP_OTHER.get(),
                                            Placeholder.parsed("player", targetName),
                                            Placeholder.parsed("target", targetToName)
                                    ));
                                    if (sender instanceof Player pSender)
                                        sounds.get("player-ctp").play(pSender);

                                    if (INSTANCE.getServerId().equals(sourceServer)) {
                                        final var bukkitTarget = Bukkit.getPlayer(targetId);
                                        if (bukkitTarget == null) {
                                            DEBUG_LOGGER.error(DebugSourceImpl.PLAYER_TP, sender, "Could not find player " + targetName + " on server " + sourceServer + "!");
                                            return;
                                        }

                                        final var bukkitTargetTo = Bukkit.getPlayer(targetToId);
                                        if (bukkitTargetTo != null) {
                                            bukkitTarget.teleportAsync(bukkitTargetTo.getLocation(), PlayerTeleportEvent.TeleportCause.COMMAND);
                                        } else {
                                            remotePlayerManager.teleportToRemotePlayer(
                                                    targetId,
                                                    targetToId
                                            );
                                        }
                                    } else {
                                        remotePlayerManager.teleportToRemotePlayer(
                                                targetId,
                                                targetToId
                                        );
                                    }
                                })
                );
    }
}
