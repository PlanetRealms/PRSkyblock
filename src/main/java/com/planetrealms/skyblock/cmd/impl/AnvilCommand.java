package com.planetrealms.skyblock.cmd.impl;

import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.inventory.MenuType;

@PRCommand
public class AnvilCommand extends PaperUsageCommandTree {
    private final PRSounds sounds = PRSkyblock.INSTANCE.getSounds();

    public AnvilCommand() {
        super("anvil");

        this.withPermission("pr.command.anvil")
                .executesPlayer((sender, args) -> {
                    sender.openInventory(MenuType.Typed.ANVIL.create(sender));
                    sounds.get("player-anvil").play(sender);
                });
    }
}
