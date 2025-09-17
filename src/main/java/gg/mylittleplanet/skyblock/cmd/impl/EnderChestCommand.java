package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import org.bukkit.entity.Player;

@MLPCommand
public class EnderChestCommand extends CommandAPICommand {
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();

    public EnderChestCommand() {
        super("enderchest");

        this.withPermission("mlp.command.enderchest")
                .withAliases("ec")
                .executesPlayer((sender, args) -> {
                    sender.openInventory(sender.getEnderChest());
                    sounds.get("player-enderchest").play(sender);
                })
                .withArguments(new PlayerArgument("player")
                        .setOptional(true)
                        .withPermission("mlp.admin.command.enderchest")
                        .executesPlayer((sender, args) -> {
                            final var target = args.getByClass(0, Player.class);

                            sender.openInventory(target.getEnderChest());
                            sounds.get("player-enderchest").play(sender);
                        })
                );
    }
}
