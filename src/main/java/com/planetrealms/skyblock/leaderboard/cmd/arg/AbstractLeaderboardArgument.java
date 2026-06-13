package com.planetrealms.skyblock.leaderboard.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.LeaderboardManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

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
