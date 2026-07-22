package com.planetrealms.skyblock.cmd.impl;

import com.planetrealms.commandapi.arguments.EntitySelectorArgument;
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
public class FlyCommand extends PaperUsageCommandTree {
    private final PRSounds sounds = PRSkyblock.INSTANCE.getSounds();

    public FlyCommand() {
        super("fly");

        this.withPermission("pr.command.fly")
                .executesPlayer((sender, args) -> {
                    if (sender.getAllowFlight()) {
                        sender.setAllowFlight(false);
                        sender.setFlying(false);

                        sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_FLY_OFF.get()));
                        sounds.get("player-fly-off").play(sender);
                    } else {
                        sender.setAllowFlight(true);
                        sender.setFlying(true);

                        sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_FLY_ON.get()));
                        sounds.get("player-fly-on").play(sender);
                    }
                })
                .then(new EntitySelectorArgument.OnePlayer("player")
                        .withPermission("pr.admin.command.fly")
                        .executes((sender, args) -> {
                            final CommandSender cmdTarget = args.getOrDefaultUnchecked(0, sender);
                            if (!(cmdTarget instanceof Player target)) {
                                sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_COMMAND_ONLY.get()));
                                return;
                            }

                            if (target.getAllowFlight()) {
                                target.setAllowFlight(false);
                                target.setFlying(false);

                                target.sendMessage(ColorUtils.color(
                                        PRMessages.PLAYER_FLY_OFF_RECIPIENT.get(),
                                        Placeholder.parsed("player", sender.getName())
                                ));
                                sounds.get("player-fly-off-recipient").play(target);

                                sender.sendMessage(ColorUtils.color(
                                        PRMessages.PLAYER_FLY_OFF_SENDER.get(),
                                        Placeholder.parsed("player", target.getName())
                                ));
                                if (sender instanceof Player player)
                                    sounds.get("player-fly-off-sender").play(player);
                            } else {
                                target.setAllowFlight(true);
                                target.setFlying(true);

                                target.sendMessage(ColorUtils.color(
                                        PRMessages.PLAYER_FLY_ON_RECIPIENT.get(),
                                        Placeholder.parsed("player", sender.getName())
                                ));
                                sounds.get("player-fly-on-recipient").play(target);

                                sender.sendMessage(ColorUtils.color(
                                        PRMessages.PLAYER_FLY_ON_SENDER.get(),
                                        Placeholder.parsed("player", target.getName())
                                ));
                                if (sender instanceof Player player)
                                    sounds.get("player-fly-on-sender").play(player);
                            }
                        })
                );
    }
}
