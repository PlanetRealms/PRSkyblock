package gg.mylittleplanet.skyblock.leaderboard.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.leaderboard.AbstractLeaderboard;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class AbstractLeaderboardArgument extends CustomArgument<AbstractLeaderboard, String> {

    public AbstractLeaderboardArgument() {
        super(new StringArgument("leaderboard"), info -> {
            final LeaderboardManager leaderboardManager = INSTANCE.getLeaderboardManager();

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
                INSTANCE.getLeaderboardManager().getLeaderboardNames()
        ));
    }
}
