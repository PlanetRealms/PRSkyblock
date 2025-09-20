package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

@MLPCommand
public class ClearInventoryCommand extends CommandAPICommand {
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();

    public ClearInventoryCommand() {
        super("clearinventory");

        this.withPermission("mlp.admin.command.clearinventory")
                .withAliases("ci")
                .withArguments(
                        new PlayerArgument("player")
                                .setOptional(true)
                )
                .executesPlayer((sender, args) -> {
                    final var target = args.getByClassOrDefault(0, Player.class, sender);
                    target.getInventory().clear();

                    if (target.equals(sender)) {
                        sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_CLEARINVENTORY.get()));
                        sounds.get("player-clearinventory").play(sender);
                    } else {
                        sender.sendMessage(ColorUtils.color(
                                MLPMessages.PLAYER_CLEARINVENTORY_SENDER.get(),
                                Placeholder.parsed("player", target.getName())
                        ));
                        sounds.get("player-clearinventory-sender").play(sender);

                        target.sendMessage(ColorUtils.color(
                                MLPMessages.PLAYER_CLEARINVENTORY_RECIPIENT.get(),
                                Placeholder.parsed("player", sender.getName())
                        ));
                        sounds.get("player-clearinventory-recipient").play(target);
                    }
                });
    }
}
