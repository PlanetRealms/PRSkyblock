package com.planetrealms.skyblock.actions.impl.player;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.actions.CustomAction;
import com.planetrealms.skyblock.actions.context.PlayerActionContext;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.custom.CustomLeaderboardType;
import com.planetrealms.skyblock.leaderboard.gui.CustomLeaderboardGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class OpenLeaderboardAction extends CustomAction<PlayerActionContext> {

    @Override
    public boolean runAction(@NotNull PlayerActionContext contextType,
                             @NotNull String @NotNull [] args,
                             @NotNull Map<@NotNull String, @NotNull String> runtimePlaceholders) {
        final @NotNull PRPlayer player = contextType.getPlayer();
        final Player bukkitPlayer = player.getOnlinePlayer();

        final String leaderboardName = args[0];
        final CustomLeaderboardType customLeaderboardType = INSTANCE.getCustomLeaderboardTypeManager().get(leaderboardName);
        if (customLeaderboardType == null) {
            bukkitPlayer.sendMessage("Invalid arguments! Check that the specified leaderboard is valid.");
            DEBUG_LOGGER.error(
                    DebugSourceImpl.CUSTOM_ACTION,
                    "Invalid leaderboard specified in an open leaderboard action"
            );
            return false;
        }

        final AbstractLeaderboard leaderboard = INSTANCE.getLeaderboardManager().getLeaderboard(leaderboardName);
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> new CustomLeaderboardGUI(player, leaderboard).show(bukkitPlayer)));
        return true;
    }

    @Override
    public @NotNull Class<PlayerActionContext> getContextClass() {
        return PlayerActionContext.class;
    }
}
