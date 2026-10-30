package com.planetrealms.skyblock.leaderboard.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.leaderboard.hologram.LeaderboardHologramType;

import java.util.Arrays;

public class LeaderboardHologramTypeArgument extends CustomArgument<LeaderboardHologramType, String> {

    public LeaderboardHologramTypeArgument() {
        super(new StringArgument("type"), info -> {
            final LeaderboardHologramType type = LeaderboardHologramType.fromName(info.input());
            if (type == null)
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color("<red>Unknown hologram type: " + info.input()));

            return type;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(_ ->
                Arrays.stream(LeaderboardHologramType.values())
                        .map(Enum::name)
                        .toList()
        ));
    }
}
