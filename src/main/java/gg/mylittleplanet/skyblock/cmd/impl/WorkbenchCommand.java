package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.inventory.MenuType;

@MLPCommand
public class WorkbenchCommand extends PaperUsageCommandTree {
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();

    public WorkbenchCommand() {
        super("workbench");

        this.withPermission("mlp.command.workbench")
                .withAliases("craft", "wb")
                .executesPlayer((sender, args) -> {
                    sender.openInventory(MenuType.Typed.CRAFTING.create(sender));
                    sounds.get("player-workbench").play(sender);
                });
    }
}
