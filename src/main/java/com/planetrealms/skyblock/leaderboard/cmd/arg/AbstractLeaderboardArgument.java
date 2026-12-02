package com.planetrealms.skyblock.leaderboard.cmd.arg;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.toolkit.command.arg.DataMapArgument;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class AbstractLeaderboardArgument extends DataMapArgument<AbstractLeaderboard> {

    public AbstractLeaderboardArgument() {
        super("leaderboard", INSTANCE.getLeaderboardManager());
    }

    @Override
    protected @NotNull Component getInvalidMessage(@NotNull String input) {
        return ColorUtils.color(
                "<red>Invalid leaderboard specified: <leaderboard>",
                Placeholder.parsed("leaderboard", input)
        );
    }
}
