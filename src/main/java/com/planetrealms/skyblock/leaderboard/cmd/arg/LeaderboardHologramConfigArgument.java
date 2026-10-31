package com.planetrealms.skyblock.leaderboard.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.leaderboard.config.LeaderboardHologramConfig;

import java.util.Locale;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class LeaderboardHologramConfigArgument extends CustomArgument<LeaderboardHologramConfig, String> {

    public LeaderboardHologramConfigArgument() {
        super(new StringArgument("config"), info -> {
            final LeaderboardHologramConfig config = INSTANCE.getLeaderboardHologramConfigManager()
                    .get(info.input().toLowerCase(Locale.ROOT));
            if (config == null)
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        "<red>Unknown leaderboard hologram config: " + info.input()
                ));

            return config;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(_ ->
                INSTANCE.getLeaderboardHologramConfigManager().getKeys()
        ));
    }
}
