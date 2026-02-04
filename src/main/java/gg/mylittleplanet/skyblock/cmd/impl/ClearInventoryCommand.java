package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@MLPCommand
public class ClearInventoryCommand extends PaperUsageCommandTree {
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();

    public ClearInventoryCommand() {
        super("clearinventory");

        this.withPermission("mlp.admin.command.clearinventory")
                .withAliases("ci")
                .then(
                        new PlayerArgument("player")
                                .setOptional(true)
                                .executes((sender, args) -> {
                                    final CommandSender cmdTarget = args.getOrDefaultUnchecked(0, sender);
                                    if (!(cmdTarget instanceof Player target)) {
                                        sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_COMMAND_ONLY.get()));
                                        return;
                                    }
                                    target.getInventory().clear();

                                    if (target.equals(sender)) {
                                        sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_CLEARINVENTORY.get()));
                                        if (sender instanceof Player player)
                                            sounds.get("player-clearinventory").play(player);
                                    } else {
                                        sender.sendMessage(ColorUtils.color(
                                                MLPMessages.PLAYER_CLEARINVENTORY_SENDER.get(),
                                                Placeholder.parsed("player", target.getName())
                                        ));
                                        if (sender instanceof Player player)
                                            sounds.get("player-clearinventory-sender").play(player);

                                        target.sendMessage(ColorUtils.color(
                                                MLPMessages.PLAYER_CLEARINVENTORY_RECIPIENT.get(),
                                                Placeholder.parsed("player", sender.getName())
                                        ));
                                        sounds.get("player-clearinventory-recipient").play(target);
                                    }
                                })
                );
    }
}
