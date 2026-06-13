package com.planetrealms.skyblock.cmd.impl;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.rank.RankGUI;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.entity.Player;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class RanksCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    public RanksCommand() {
        super("ranks");
        this.withAliases("starshop")
                .executesPlayer(this::onRanks);
    }

    private void onRanks(Player player, CommandArguments args) {
        final PRPlayer PRPlayer = this.playerManager.getFromCache(player.getUniqueId());
        new RankGUI(PRPlayer).show(player);
    }
}
