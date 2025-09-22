package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.arguments.IntegerArgument;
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
public class FlySpeedCommand extends UsageCommandTree {
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();

    public FlySpeedCommand() {
        super("flyspeed");

        this.withPermission("mlp.command.flyspeed")
                .executesPlayer((sender, args) -> {
                    final int speed = args.getByClass(0, Integer.class);
                    final float flySpeed = getRealFlySpeed(speed);
                    sender.setFlySpeed(flySpeed);

                    sender.sendMessage(ColorUtils.color(
                            MLPMessages.PLAYER_FLYSPEED_SET.get(),
                            Placeholder.parsed("speed", String.valueOf(speed))
                    ));
                    sounds.get("player-flyspeed-set").play(sender);
                })
                .thenNestedWithUsage(
                        new IntegerArgument("speed", 1, 10),
                        new PlayerArgument("player")
                                .withPermission("mlp.admin.command.flyspeed")
                                // FIXME make work for console as well with target
                                .executesPlayer((sender, args) -> {
                                    final int speed = args.getByClass(0, Integer.class);
                                    final float flySpeed = getRealFlySpeed(speed);
                                    final var target = args.getByClass(1, Player.class);
                                    target.setFlySpeed(flySpeed);

                                    target.sendMessage(ColorUtils.color(
                                            MLPMessages.PLAYER_FLYSPEED_SET_RECIPIENT.get(),
                                            Placeholder.parsed("speed", String.valueOf(speed)),
                                            Placeholder.parsed("player", sender.getName())
                                    ));
                                    sounds.get("player-flyspeed-set-recipient").play(target);

                                    sender.sendMessage(ColorUtils.color(
                                            MLPMessages.PLAYER_FLYSPEED_SET_SENDER.get(),
                                            Placeholder.parsed("speed", String.valueOf(speed)),
                                            Placeholder.parsed("player", target.getName())
                                    ));
                                    sounds.get("player-flyspeed-set-sender").play(sender);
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
