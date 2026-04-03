package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.rank.RankGUI;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.entity.Player;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class RanksCommand extends PaperUsageCommandTree {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    public RanksCommand() {
        super("ranks");
        this.withAliases("starshop")
                .executesPlayer(this::onRanks);
    }

    private void onRanks(Player player, CommandArguments args) {
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        new RankGUI(mlpPlayer).show(player);
    }
}
