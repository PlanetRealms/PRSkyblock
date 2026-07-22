package com.planetrealms.skyblock.cmd.impl;

import com.planetrealms.commandapi.arguments.EntitySelectorArgument;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.entity.Player;

@PRCommand
public class EnderChestCommand extends PaperUsageCommandTree {
    private final PRSounds sounds = PRSkyblock.INSTANCE.getSounds();

    public EnderChestCommand() {
        super("enderchest");

        this.withPermission("pr.command.enderchest")
                .withAliases("ec")
                .executesPlayer((sender, args) -> {
                    sender.openInventory(sender.getEnderChest());
                    sounds.get("player-enderchest").play(sender);
                })
                .then(new EntitySelectorArgument.OnePlayer("player")
                        .withPermission("pr.admin.command.enderchest")
                        .executesPlayer((sender, args) -> {
                            final var target = args.getByClass(0, Player.class);

                            sender.openInventory(target.getEnderChest());
                            sounds.get("player-enderchest").play(sender);
                        })
                );
    }
}
