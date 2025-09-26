package gg.mylittleplanet.skyblock.player.tp.cmd;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.skyblock.player.tp.TPRequest;
import gg.mylittleplanet.skyblock.player.tp.cmd.arg.TPRequestArgument;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class TPDenyCommand extends UsageCommandTree {
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    public TPDenyCommand() {
        super("tpdeny");

        this.executesPlayer((sender, args) -> {
                    // FIXME clear all pending requests
                    final List<TPRequest> requests = teleportManager.getPendingRequests(sender.getUniqueId());
                    if (requests.isEmpty()) {
                        // FIXME make configurable and add sound
                        sender.sendMessage("§cYou have no pending teleport requests.");
                        return;
                    }

                    target.sendMessage(ColorUtils.color(
                            MLPMessages.PLAYER_TPA_DENY_ALL_TARGET.get(),
                            Placeholder.parsed("player", targetName)
                    ));
                    sounds.get("player-tpa-deny-all-target").play(target);
                    requests.forEach(request -> teleportManager.denyRequest(sender, request));
                })
                .then(new TPRequestArgument()
                        .executesPlayer((sender, args) -> {
                            final TPRequest tpRequest = args.getUnchecked(0);

                            target.sendMessage(ColorUtils.color(
                                    MLPMessages.PLAYER_TPA_DENY_TARGET.get(),
                                    Placeholder.parsed("player", targetName)
                            ));
                            sounds.get("player-tpa-deny-target").play(target);

                            teleportManager.denyRequest(sender, tpRequest);
                        })
                );
    }
}
