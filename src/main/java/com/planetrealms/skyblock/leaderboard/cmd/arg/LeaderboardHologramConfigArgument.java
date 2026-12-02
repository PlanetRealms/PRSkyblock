package com.planetrealms.skyblock.leaderboard.cmd.arg;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.leaderboard.config.LeaderboardHologramConfig;
import com.planetrealms.toolkit.command.arg.DataMapArgument;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class LeaderboardHologramConfigArgument extends DataMapArgument<LeaderboardHologramConfig> {

    public LeaderboardHologramConfigArgument() {
        super("config", INSTANCE.getLeaderboardHologramConfigManager());
    }

    @Override
    protected @NotNull Component getInvalidMessage(@NotNull String input) {
        return ColorUtils.color("<red>Unknown leaderboard hologram config: " + input);
    }
}
