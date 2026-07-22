package com.planetrealms.skyblock.cmd.impl;

import com.planetrealms.commandapi.arguments.EntitySelectorArgument;
import com.planetrealms.commandapi.arguments.IntegerArgument;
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
public class FlySpeedCommand extends PaperUsageCommandTree {
    private final PRSounds sounds = PRSkyblock.INSTANCE.getSounds();

    public FlySpeedCommand() {
        super("flyspeed");

        this.withPermission("pr.command.flyspeed")
                .then(new IntegerArgument("speed", 1, 10)
                        .executesPlayer((sender, args) -> {
                            final int speed = args.getByClass(0, Integer.class);
                            final float flySpeed = getRealFlySpeed(speed);
                            sender.setFlySpeed(flySpeed);

                            sender.sendMessage(ColorUtils.color(
                                    PRMessages.PLAYER_FLYSPEED_SET.get(),
                                    Placeholder.parsed("speed", String.valueOf(speed))
                            ));
                            sounds.get("player-flyspeed-set").play(sender);
                        }))
                .thenNestedWithUsage(
                        new IntegerArgument("speed", 1, 10),
                        new EntitySelectorArgument.OnePlayer("player")
                                .withPermission("pr.admin.command.flyspeed")
                                .executes((sender, args) -> {
                                    final int speed = args.getByClass(0, Integer.class);
                                    final float flySpeed = getRealFlySpeed(speed);
                                    final CommandSender cmdTarget = args.getOrDefaultUnchecked(1, sender);
                                    if (!(cmdTarget instanceof Player target)) {
                                        sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_COMMAND_ONLY.get()));
                                        return;
                                    }
                                    target.setFlySpeed(flySpeed);

                                    target.sendMessage(ColorUtils.color(
                                            PRMessages.PLAYER_FLYSPEED_SET_RECIPIENT.get(),
                                            Placeholder.parsed("speed", String.valueOf(speed)),
                                            Placeholder.parsed("player", sender.getName())
                                    ));
                                    sounds.get("player-flyspeed-set-recipient").play(target);

                                    sender.sendMessage(ColorUtils.color(
                                            PRMessages.PLAYER_FLYSPEED_SET_SENDER.get(),
                                            Placeholder.parsed("speed", String.valueOf(speed)),
                                            Placeholder.parsed("player", target.getName())
                                    ));
                                    if (sender instanceof Player player)
                                        sounds.get("player-flyspeed-set-sender").play(player);
                                })
                );
    }

    private float getRealFlySpeed(float userSpeed) {
        final float defaultSpeed = 0.1f;
        final float maxSpeed = 1.0f;
        if (userSpeed < 1f) {
            return defaultSpeed * userSpeed;
        } else {
            float ratio = ((userSpeed - 1f) / 9f) * (maxSpeed - defaultSpeed);
            return ratio + defaultSpeed;
        }
    }
}
