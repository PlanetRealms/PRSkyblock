package gg.mylittleplanet.skyblock.leaderboard.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.leaderboard.custom.CustomLeaderboardType;
import gg.mylittleplanet.skyblock.leaderboard.custom.CustomLeaderboardTypeManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class CustomLeaderboardTypeArgument extends CustomArgument<CustomLeaderboardType, String> {

    public CustomLeaderboardTypeArgument() {
        super(new StringArgument("leaderboard"), info -> {
            final CustomLeaderboardTypeManager leaderboardManager = INSTANCE.getCustomLeaderboardTypeManager();

            final String leaderboardName = info.input();

            return leaderboardManager.getOrThrow(
                    leaderboardName,
                    () -> CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                            "<red>Invalid leaderboard specified: <leaderboard>",
                            Placeholder.parsed("leaderboard", leaderboardName)
                    ))
            );
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info ->
                INSTANCE.getCustomLeaderboardTypeManager().getKeys()
        ));
    }
}
