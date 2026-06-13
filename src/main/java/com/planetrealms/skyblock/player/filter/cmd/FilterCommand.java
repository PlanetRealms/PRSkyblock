package com.planetrealms.skyblock.player.filter.cmd;

import com.planetrealms.commandapi.arguments.IntegerArgument;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.filter.PlayerFilter;
import com.planetrealms.skyblock.player.filter.gui.PlayerFilterGUI;
import com.planetrealms.skyblock.player.filter.gui.PlayerFilterSelectionGUI;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;

import java.util.ArrayList;
import java.util.Optional;

@PRCommand
public class FilterCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = PRSkyblock.INSTANCE.getPlayerManager();

    public FilterCommand() {
        super("filter");

        this.then(new IntegerArgument("number", 1, 9)
                .setOptional(true)
                .executesPlayer((sender, args) -> {
                    final Optional<Integer> number = args.getOptionalUnchecked(0);

                    final PRPlayer player = this.playerManager.getFromCache(sender.getUniqueId());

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
