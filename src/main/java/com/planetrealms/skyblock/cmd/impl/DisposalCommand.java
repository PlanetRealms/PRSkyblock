package com.planetrealms.skyblock.cmd.impl;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;

@PRCommand
public class DisposalCommand extends PaperUsageCommandTree {
    private final PRSounds sounds = PRSkyblock.INSTANCE.getSounds();

    public DisposalCommand() {
        super("disposal");

        this.withPermission("pr.command.disposal")
                .withAliases("trash")
                .executesPlayer((sender, args) -> {
                    final Inventory inv = Bukkit.createInventory(null, 54, ColorUtils.color("Disposal"));
                    sender.openInventory(inv);
                    sounds.get("disposal-gui-open").play(sender);
                });
    }
}
