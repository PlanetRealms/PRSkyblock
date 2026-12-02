package com.planetrealms.skyblock.leaderboard.cmd.arg;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.leaderboard.hologram.LeaderboardHologram;
import com.planetrealms.toolkit.command.arg.DataMapArgument;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class LeaderboardHologramArgument extends DataMapArgument<LeaderboardHologram> {

    public LeaderboardHologramArgument() {
        super("id", INSTANCE.getLeaderboardHologramManager());
    }

    @Override
    protected @NotNull Component getInvalidMessage(@NotNull String input) {
        return ColorUtils.color("<red>Unknown hologram ID. Use /adminleaderboard hologram list.");
    }
}
