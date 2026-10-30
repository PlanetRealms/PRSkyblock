package com.planetrealms.skyblock.crate.cmd;

import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.crate.cmd.arg.CrateArgument;
import com.planetrealms.skyblock.crate.config.CrateConfig;
import com.planetrealms.skyblock.crate.gui.CrateOpenGUI;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import org.jetbrains.annotations.NotNullByDefault;

@NotNullByDefault
@PRCommand
public class CrateCommand extends PaperUsageCommandTree {

    public CrateCommand() {
        super("crate");

        this.then(new CrateArgument()
                .executesPlayer((sender, args) -> {
                    final CrateConfig crate = args.getUnchecked(0);
                    new CrateOpenGUI(crate, sender).show(sender);
                })
        );
    }
}
