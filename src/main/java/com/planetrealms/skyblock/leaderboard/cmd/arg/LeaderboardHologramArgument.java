package com.planetrealms.skyblock.leaderboard.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.leaderboard.hologram.LeaderboardHologram;

import java.util.Locale;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class LeaderboardHologramArgument extends CustomArgument<LeaderboardHologram, String> {

    public LeaderboardHologramArgument() {
        super(new StringArgument("id"), info -> {
            final LeaderboardHologram hologram = INSTANCE.getLeaderboardHologramManager().get(info.input().toLowerCase(Locale.ROOT));
            if (hologram == null)
                throw CustomArgumentException.fromAdventureComponent(
                        ColorUtils.color("<red>Unknown hologram ID. Use /adminleaderboard hologram list.")
                );

            return hologram;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info ->
                INSTANCE.getLeaderboardHologramManager().getKeys()
        ));
    }
}
