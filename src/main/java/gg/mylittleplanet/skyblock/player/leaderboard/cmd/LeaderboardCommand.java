package gg.mylittleplanet.skyblock.player.leaderboard.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.player.leaderboard.gui.PlayerLeaderboardGUI;
import org.bukkit.entity.Player;

@MLPCommand
public class LeaderboardCommand extends CommandAPICommand {
    public LeaderboardCommand() {
        super("leaderboard");
        this.executesPlayer(this::onMenu);
    }

    private void onMenu(Player player, CommandArguments args) {
        new PlayerLeaderboardGUI(MLPEconomyType.MONEY).show(player);
    }
}
