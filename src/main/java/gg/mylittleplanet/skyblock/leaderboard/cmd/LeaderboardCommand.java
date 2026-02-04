package gg.mylittleplanet.skyblock.leaderboard.cmd;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.leaderboard.gui.PlayerLeaderboardGUI;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.entity.Player;

@MLPCommand
public class  LeaderboardCommand extends PaperUsageCommandTree {
    public LeaderboardCommand() {
        super("leaderboard");

        this.withAliases("baltop")
                .executesPlayer(this::onMenu);
    }

    private void onMenu(Player player, CommandArguments args) {
        final MLPPlayer mlpPlayer = MLPSkyblock.INSTANCE.getPlayerManager().getFromCache(player.getUniqueId());
        new PlayerLeaderboardGUI(mlpPlayer, MLPEconomyType.MONEY).show(player);
    }
}
