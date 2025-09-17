package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;

@MLPCommand
public class DisposalCommand extends CommandAPICommand {

    public DisposalCommand() {
        super("disposal");

        this.withPermission("mlp.command.disposal")
                .withAliases("trash")
                .executesPlayer((sender, args) -> {
                    // FIXME add sound and make configurable
                    final Inventory inv = Bukkit.createInventory(null, 54, ColorUtils.color("Disposal"));
                    sender.openInventory(inv);
                });
    }
}
