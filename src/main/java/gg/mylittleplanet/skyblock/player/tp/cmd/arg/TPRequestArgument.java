package gg.mylittleplanet.skyblock.player.tp.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import org.bukkit.entity.Player;

import java.util.UUID;

public class TPRequestArgument extends CustomArgument<UUID, String> {

    public TPRequestArgument() {
        super(new StringArgument("requester"), info -> {
            if (!(info.sender() instanceof Player player))
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLAYER_COMMAND_ONLY.get()
                ));

            final String requesterName = info.currentInput();
            final UUID requesterId = MLPSkyblock.INSTANCE.getPlayerManager().getPlayerIdByName(requesterName);
            final PlayerTeleportManager teleportManager = MLPSkyblock.INSTANCE.getPlayerTeleportManager();

            if (!teleportManager.hasTPRequest(player.getUniqueId(), requesterId)) {
                // FIXME send configurable msg and sound
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        "<red>No pending teleport request from " + requesterName + " found."
                ));
            }

            return requesterId;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info -> {
            if (!(info.sender() instanceof Player player))
                return null;

            final PlayerTeleportManager teleportManager = MLPSkyblock.INSTANCE.getPlayerTeleportManager();
            return teleportManager.getPendingRequests(player.getUniqueId()).stream()
                    .map(uuid -> MLPSkyblock.INSTANCE.getPlayerManager().getPlayerNameById(uuid))
                    .toList();
        }));
    }
}
