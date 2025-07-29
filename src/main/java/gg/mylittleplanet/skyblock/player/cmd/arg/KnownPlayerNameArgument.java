package gg.mylittleplanet.skyblock.player.cmd.arg;

import com.google.common.collect.BiMap;
import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Custom argument containing all known player names.
 * Player name is known if it exists in the database.
 * If the player name is not known, an error is thrown
 * and a sound is played to the player.
 * The argument also provides suggestions for all known player names.
 */
public class KnownPlayerNameArgument extends CustomArgument<String, String> {

    public KnownPlayerNameArgument(@NotNull String nodeName) {
        super(new StringArgument(nodeName), info -> {
            final String playerName = info.input();

            final BiMap<UUID, String> allPlayers = INSTANCE.getPlayerManager().getAllDatabasePlayers();

            if (!allPlayers.containsValue(playerName)) {
                if (info.sender() instanceof Player player)
                    INSTANCE.getSounds().get("unknown-player").play(player);
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.UNKNOWN_PLAYER.getValue(),
                        Placeholder.parsed("player", playerName)
                ));
            }

            return playerName;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info ->
                INSTANCE.getPlayerManager().getAllDatabasePlayers().values()
        ));
    }
}
