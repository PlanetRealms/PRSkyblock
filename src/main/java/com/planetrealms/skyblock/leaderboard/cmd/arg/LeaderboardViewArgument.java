package com.planetrealms.skyblock.leaderboard.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.leaderboard.LeaderboardManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class LeaderboardViewArgument extends CustomArgument<String, String> {

    public LeaderboardViewArgument() {
        super(new StringArgument("leaderboard"), info -> {
            final LeaderboardManager leaderboardManager = INSTANCE.getLeaderboardManager();
            final String input = info.input();
            final String viewName = leaderboardManager.resolveLeaderboardViewName(input);

            if (viewName == null)
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        "<red>Invalid leaderboard specified: <leaderboard>",
                        Placeholder.parsed("leaderboard", input)
                ));

            return viewName;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info ->
                INSTANCE.getLeaderboardManager().getLeaderboardViewNames()
        ));
    }
}
