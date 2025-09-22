package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;

@MLPCommand
public class HealCommand extends UsageCommandTree {
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();

    public HealCommand() {
        super("heal");

        this.withPermission("mlp.command.heal")
                .executesPlayer((sender, args) -> {
                    sender.setHealth(sender.getAttribute(Attribute.MAX_HEALTH).getValue());

                    sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_HEAL.get()));
                    sounds.get("player-heal").play(sender);
                })
                .then(new PlayerArgument("player")
                        .withPermission("mlp.admin.command.feed")
                        // FIXME make work for console as well with target
                        .executesPlayer((sender, args) -> {
                            final var target = args.getByClass(0, Player.class);
                            target.setHealth(target.getAttribute(Attribute.MAX_HEALTH).getValue());

                            target.sendMessage(ColorUtils.color(
                                    MLPMessages.PLAYER_HEAL_RECIPIENT.get(),
                                    Placeholder.parsed("player", sender.getName())
                            ));
                            sounds.get("player-heal-recipient").play(target);

                            sender.sendMessage(ColorUtils.color(
                                    MLPMessages.PLAYER_HEAL_SENDER.get(),
                                    Placeholder.parsed("player", target.getName())
                            ));
                            sounds.get("player-heal-sender").play(sender);
                        })
                );
    }
}
