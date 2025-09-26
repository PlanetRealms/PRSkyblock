package gg.mylittleplanet.skyblock.player.tp.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.tp.PlayerTPRequestManager;
import gg.mylittleplanet.skyblock.player.tp.TPRequest;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.Objects;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class TPRequestArgument extends CustomArgument<TPRequest, String> {

    public TPRequestArgument() {
        super(new StringArgument("requester"), info -> {
            if (!(info.sender() instanceof Player player))
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLAYER_COMMAND_ONLY.get()
                ));

            final String requesterName = info.currentInput();
            final UUID requesterId = INSTANCE.getPlayerManager().getPlayerIdByName(requesterName);
            final PlayerTPRequestManager tpRequestManager = INSTANCE.getPlayerTPRequestManager();

            final TPRequest request = tpRequestManager.getPendingRequests(player.getUniqueId()).stream()
                    .filter(req -> req.senderId().equals(requesterId))
                    .findFirst()
                    .orElse(null);

            if (request == null) {
                INSTANCE.getSounds().get("player-tpa-none-pending-target").play(player);
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLAYER_TPA_NONE_PENDING_TARGET.get(),
                        Placeholder.parsed("player", requesterName)
                ));
            }

            return request;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info -> {
            if (!(info.sender() instanceof Player player))
                return null;

            final PlayerTPRequestManager tpRequestManager = INSTANCE.getPlayerTPRequestManager();
            return tpRequestManager.getPendingRequests(player.getUniqueId()).stream()
                    .map(request -> INSTANCE.getPlayerManager().getPlayerNameById(request.senderId()))
                    .filter(Objects::nonNull)
                    .toList();
        }));
    }
}
