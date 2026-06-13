package com.planetrealms.skyblock.leaderboard.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.leaderboard.custom.CustomLeaderboardType;
import com.planetrealms.skyblock.leaderboard.custom.CustomLeaderboardTypeManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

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
