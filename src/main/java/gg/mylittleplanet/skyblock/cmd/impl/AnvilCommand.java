package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.inventory.MenuType;

@MLPCommand
public class AnvilCommand extends PaperUsageCommandTree {
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();

    public AnvilCommand() {
        super("anvil");

        this.withPermission("mlp.command.anvil")
                .executesPlayer((sender, args) -> {
                    sender.openInventory(MenuType.Typed.ANVIL.create(sender));
                    sounds.get("player-anvil").play(sender);
                });
    }
}
