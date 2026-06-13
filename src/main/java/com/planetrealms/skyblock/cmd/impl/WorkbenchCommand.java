package com.planetrealms.skyblock.cmd.impl;

import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.inventory.MenuType;

@PRCommand
public class WorkbenchCommand extends PaperUsageCommandTree {
    private final PRSounds sounds = PRSkyblock.INSTANCE.getSounds();

    public WorkbenchCommand() {
        super("workbench");

        this.withPermission("pr.command.workbench")
                .withAliases("craft", "wb")
                .executesPlayer((sender, args) -> {
                    sender.openInventory(MenuType.Typed.CRAFTING.create(sender));
                    sounds.get("player-workbench").play(sender);
                });
    }
}
