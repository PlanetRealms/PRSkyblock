package gg.mylittleplanet.skyblock.player.tp.cmd;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.tp.PlayerTPRequestManager;
import gg.mylittleplanet.skyblock.player.tp.TPRequest;
import gg.mylittleplanet.skyblock.player.tp.cmd.arg.TPRequestArgument;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class TPDenyCommand extends PaperUsageCommandTree {
    private final PlayerTPRequestManager tpRequestManager = INSTANCE.getPlayerTPRequestManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    public TPDenyCommand() {
        super("tpdeny");

        this.executesPlayer((sender, args) -> {
                    final List<TPRequest> requests = tpRequestManager.getPendingRequests(sender.getUniqueId());
                    if (requests.isEmpty()) {
                        sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_TPA_NONE_PENDING.get()));
                        sounds.get("player-tpa-none-pending").play(sender);
                        return;
                    }

                    requests.forEach(request -> tpRequestManager.denyRequest(sender, request));

                    sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_TPA_DENY_ALL_TARGET.get()));
                    sounds.get("player-tpa-deny-all-target").play(sender);
                })
                .then(new TPRequestArgument()
                        .executesPlayer((sender, args) -> {
                            final TPRequest tpRequest = args.getUnchecked(0);

                            tpRequestManager.denyRequest(sender, tpRequest);

                            final String senderName = playerManager.getPlayerNameByIdSafe(tpRequest.senderId());
                            sender.sendMessage(ColorUtils.color(
                                    MLPMessages.PLAYER_TPA_DENY_TARGET.get(),
                                    Placeholder.parsed("player", senderName)
                            ));
                            sounds.get("player-tpa-deny-target").play(sender);
                        })
                );
    }
}
