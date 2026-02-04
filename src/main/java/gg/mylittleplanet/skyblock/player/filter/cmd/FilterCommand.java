package gg.mylittleplanet.skyblock.player.filter.cmd;

import gg.mylittleplanet.commandapi.arguments.IntegerArgument;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.filter.PlayerFilter;
import gg.mylittleplanet.skyblock.player.filter.gui.PlayerFilterGUI;
import gg.mylittleplanet.skyblock.player.filter.gui.PlayerFilterSelectionGUI;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;

import java.util.ArrayList;
import java.util.Optional;

@MLPCommand
public class FilterCommand extends PaperUsageCommandTree {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    public FilterCommand() {
        super("filter");

        this.then(new IntegerArgument("number", 1, 9)
                .setOptional(true)
                .executesPlayer((sender, args) -> {
                    final Optional<Integer> number = args.getOptionalUnchecked(0);

                    final MLPPlayer player = this.playerManager.getFromCache(sender.getUniqueId());

                    if (number.isEmpty()) {
                        new PlayerFilterSelectionGUI(player).show(sender);
                        return;
                    }

                    final int filterNumber = number.get();

                    final PlayerFilter playerFilter = player.getItemFilters()
                            .computeIfAbsent(filterNumber, k -> new PlayerFilter(new ArrayList<>()));

                    new PlayerFilterGUI(playerFilter).show(sender);
                })
        );
    }
}
