package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

@MLPCommand
public class FlyCommand extends UsageCommandTree {
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();

    public FlyCommand() {
        super("fly");

        this.withPermission("mlp.command.fly")
                .executesPlayer((sender, args) -> {
                    if (sender.getAllowFlight()) {
                        sender.setAllowFlight(false);
                        sender.setFlying(false);

                        sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_FLY_OFF.get()));
                        sounds.get("player-fly-off").play(sender);
                    } else {
                        sender.setAllowFlight(true);
                        sender.setFlying(true);

                        sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_FLY_ON.get()));
                        sounds.get("player-fly-on").play(sender);
                    }
                })
                .then(new PlayerArgument("player")
                        .withPermission("mlp.admin.command.fly")
                        // FIXME make work for console as well with target
                        .executesPlayer((sender, args) -> {
                            final var target = args.getByClass(0, Player.class);

                            if (target.getAllowFlight()) {
                                target.setAllowFlight(false);
                                target.setFlying(false);

                                target.sendMessage(ColorUtils.color(
                                        MLPMessages.PLAYER_FLY_OFF_RECIPIENT.get(),
                                        Placeholder.parsed("player", sender.getName())
                                ));
                                sounds.get("player-fly-off-recipient").play(target);

                                sender.sendMessage(ColorUtils.color(
                                        MLPMessages.PLAYER_FLY_OFF_SENDER.get(),
                                        Placeholder.parsed("player", target.getName())
                                ));
                                sounds.get("player-fly-off-sender").play(sender);
                            } else {
                                target.setAllowFlight(true);
                                target.setFlying(true);

                                target.sendMessage(ColorUtils.color(
                                        MLPMessages.PLAYER_FLY_ON_RECIPIENT.get(),
                                        Placeholder.parsed("player", sender.getName())
                                ));
                                sounds.get("player-fly-on-recipient").play(target);

                                sender.sendMessage(ColorUtils.color(
                                        MLPMessages.PLAYER_FLY_ON_SENDER.get(),
                                        Placeholder.parsed("player", target.getName())
                                ));
                                sounds.get("player-fly-on-sender").play(sender);
                            }
                        })
                );
    }
}
