package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;

@MLPCommand
public class DisposalCommand extends PaperUsageCommandTree {
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();

    public DisposalCommand() {
        super("disposal");

        this.withPermission("mlp.command.disposal")
                .withAliases("trash")
                .executesPlayer((sender, args) -> {
                    final Inventory inv = Bukkit.createInventory(null, 54, ColorUtils.color("Disposal"));
                    sender.openInventory(inv);
                    sounds.get("disposal-gui-open").play(sender);
                });
    }
}
