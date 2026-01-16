package gg.mylittleplanet.skyblock.actions.impl.player;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.actions.CustomAction;
import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.skyblock.leaderboard.AbstractLeaderboard;
import gg.mylittleplanet.skyblock.leaderboard.custom.CustomLeaderboardType;
import gg.mylittleplanet.skyblock.leaderboard.gui.CustomLeaderboardGUI;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class OpenLeaderboardAction extends CustomAction<PlayerActionContext> {

    @Override
    public boolean runAction(@NotNull PlayerActionContext contextType,
                             @NotNull String @NotNull [] args,
                             @NotNull Map<@NotNull String, @NotNull String> runtimePlaceholders) {
        final @NotNull MLPPlayer player = contextType.getPlayer();
        final Player bukkitPlayer = player.getOnlinePlayer();

        final String leaderboardName = args[0];
        final CustomLeaderboardType customLeaderboardType = INSTANCE.getCustomLeaderboardTypeManager().get(leaderboardName);
        if (customLeaderboardType == null) {
            bukkitPlayer.sendMessage("Invalid arguments! Check that the specified leaderboard is valid.");
            DEBUG_LOGGER.warn(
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
