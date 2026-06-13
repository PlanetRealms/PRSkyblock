package com.planetrealms.skyblock.leaderboard.cmd;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.leaderboard.gui.PlayerLeaderboardGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.entity.Player;

@PRCommand
public class  LeaderboardCommand extends PaperUsageCommandTree {
    public LeaderboardCommand() {
        super("leaderboard");

        this.withAliases("baltop")
                .executesPlayer(this::onMenu);
    }

    private void onMenu(Player player, CommandArguments args) {
        final PRPlayer PRPlayer = PRSkyblock.INSTANCE.getPlayerManager().getFromCache(player.getUniqueId());
        new PlayerLeaderboardGUI(PRPlayer, PREconomyType.MONEY).show(player);
    }
}
