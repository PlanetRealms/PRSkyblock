package com.planetrealms.skyblock.player.tp.cmd;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.tp.PlayerTPRequestManager;
import com.planetrealms.skyblock.player.tp.TPRequest;
import com.planetrealms.skyblock.player.tp.cmd.arg.TPRequestArgument;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class TPDenyCommand extends PaperUsageCommandTree {
    private final PlayerTPRequestManager tpRequestManager = INSTANCE.getPlayerTPRequestManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PRSounds sounds = INSTANCE.getSounds();

    public TPDenyCommand() {
        super("tpdeny");

        this.executesPlayer((sender, args) -> {
                    final List<TPRequest> requests = tpRequestManager.getPendingRequests(sender.getUniqueId());
                    if (requests.isEmpty()) {
                        sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_TPA_NONE_PENDING.get()));
                        sounds.get("player-tpa-none-pending").play(sender);
                        return;
                    }

                    requests.forEach(request -> tpRequestManager.denyRequest(sender, request));

                    sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_TPA_DENY_ALL_TARGET.get()));
                    sounds.get("player-tpa-deny-all-target").play(sender);
                })
                .then(new TPRequestArgument()
                        .executesPlayer((sender, args) -> {
                            final TPRequest tpRequest = args.getUnchecked(0);

                            tpRequestManager.denyRequest(sender, tpRequest);

                            final String senderName = playerManager.getPlayerNameByIdSafe(tpRequest.senderId());
                            sender.sendMessage(ColorUtils.color(
                                    PRMessages.PLAYER_TPA_DENY_TARGET.get(),
                                    Placeholder.parsed("player", senderName)
                            ));
                            sounds.get("player-tpa-deny-target").play(sender);
                        })
                );
    }
}
