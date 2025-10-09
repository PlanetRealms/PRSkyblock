package gg.mylittleplanet.skyblock.item.worth;

import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME finish!
@MLPCommand
public class SellCommand extends UsageCommandTree {

    public SellCommand() {
        super("sell");

        this.executesPlayer((player, args) -> {
                    INSTANCE.getSounds().get("sell-gui-open").play(player);
                    new SellGUI().show(player);
                })
                .then(new LiteralArgument("hand"))
                .then(new LiteralArgument("all"));
    }
}
