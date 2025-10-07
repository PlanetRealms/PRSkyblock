package gg.mylittleplanet.skyblock.item.worth;

import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;

@MLPCommand
public class SellCommand extends UsageCommandTree {

    public SellCommand() {
        super("sell");

        this.executesPlayer((player, args) -> {
            new SellGUI().show(player);
            // FIXME play open sound
        });
    }
}
