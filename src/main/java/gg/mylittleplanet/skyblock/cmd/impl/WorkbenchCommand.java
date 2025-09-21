package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import org.bukkit.inventory.MenuType;

@MLPCommand
public class WorkbenchCommand extends UsageCommandTree {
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
