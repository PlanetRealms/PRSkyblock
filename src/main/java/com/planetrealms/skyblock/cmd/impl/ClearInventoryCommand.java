package com.planetrealms.skyblock.cmd.impl;

import com.planetrealms.commandapi.arguments.PlayerArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@PRCommand
public class ClearInventoryCommand extends PaperUsageCommandTree {
    private final PRSounds sounds = PRSkyblock.INSTANCE.getSounds();

    public ClearInventoryCommand() {
        super("clearinventory");

        this.withPermission("pr.admin.command.clearinventory")
                .withAliases("ci")
                .then(
                        new PlayerArgument("player")
                                .setOptional(true)
                                .executes((sender, args) -> {
                                    final CommandSender cmdTarget = args.getOrDefaultUnchecked(0, sender);
                                    if (!(cmdTarget instanceof Player target)) {
                                        sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_COMMAND_ONLY.get()));
                                        return;
                                    }
                                    target.getInventory().clear();

                                    if (target.equals(sender)) {
                                        sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_CLEARINVENTORY.get()));
                                        if (sender instanceof Player player)
                                            sounds.get("player-clearinventory").play(player);
                                    } else {
                                        sender.sendMessage(ColorUtils.color(
                                                PRMessages.PLAYER_CLEARINVENTORY_SENDER.get(),
                                                Placeholder.parsed("player", target.getName())
                                        ));
                                        if (sender instanceof Player player)
                                            sounds.get("player-clearinventory-sender").play(player);

                                        target.sendMessage(ColorUtils.color(
                                                PRMessages.PLAYER_CLEARINVENTORY_RECIPIENT.get(),
                                                Placeholder.parsed("player", sender.getName())
                                        ));
                                        sounds.get("player-clearinventory-recipient").play(target);
                                    }
                                })
                );
    }
}
