package com.planetrealms.skyblock.cmd;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.skyblock.config.PRMessages;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Checks the optional permission and current server type restrictions for navigation commands.
 */
@UtilityClass
public class NavigationCommandAccess {

    public static boolean check(@NotNull Player player, @Nullable String permission,
                                @NotNull Set<ProtocolServerType> allowedServerTypes) {
        if (permission != null && !permission.isBlank() && !player.hasPermission(permission)) {
            player.sendMessage(ColorUtils.color(PRMessages.NAVIGATION_COMMAND_NO_PERMISSION.get()));
            return false;
        }

        if (!allowedServerTypes.isEmpty() && !allowedServerTypes.contains(INSTANCE.getServerType())) {
            player.sendMessage(ColorUtils.color(
                    PRMessages.NAVIGATION_COMMAND_WRONG_SERVER.get(),
                    Placeholder.parsed("allowed_server_types", allowedServerTypes.stream()
                            .map(ProtocolServerType::name)
                            .reduce((a, b) -> a + ", " + b)
                            .orElse("")
                    )
            ));
            return false;
        }

        return true;
    }
}
