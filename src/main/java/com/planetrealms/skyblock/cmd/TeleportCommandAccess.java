package com.planetrealms.skyblock.cmd;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.skyblock.config.PRMessages;
import org.bukkit.entity.Player;

import java.util.Set;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Checks the optional permission and current server type restrictions for teleport commands.
 */
public final class TeleportCommandAccess {
    private TeleportCommandAccess() {}

    public static boolean check(Player player, String permission, Set<ProtocolServerType> allowedServerTypes) {
        if (permission != null && !permission.isBlank() && !player.hasPermission(permission)) {
            player.sendMessage(ColorUtils.color(PRMessages.TELEPORT_COMMAND_NO_PERMISSION.get()));
            return false;
        }

        if (!allowedServerTypes.isEmpty() && !allowedServerTypes.contains(INSTANCE.getServerType())) {
            player.sendMessage(ColorUtils.color(PRMessages.TELEPORT_COMMAND_WRONG_SERVER.get()));
            return false;
        }

        return true;
    }
}
