package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.arguments.IntegerArgument;
import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@MLPCommand
public class WalkSpeedCommand extends PaperUsageCommandTree {
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();

    public WalkSpeedCommand() {
        super("walkspeed");

        this.withPermission("mlp.command.walkspeed")
                .then(new IntegerArgument("speed", 1, 10)
                        .executesPlayer((sender, args) -> {
                            final int speed = args.getByClass(0, Integer.class);
                            final float walkSpeed = getRealWalkSpeed(speed);
                            sender.setWalkSpeed(walkSpeed);

                            sender.sendMessage(ColorUtils.color(
                                    MLPMessages.PLAYER_WALKSPEED_SET.get(),
                                    Placeholder.parsed("speed", String.valueOf(speed))
                            ));
                            sounds.get("player-walkspeed-set").play(sender);
                        }))
                .thenNestedWithUsage(
                        new IntegerArgument("speed", 1, 10),
                        new PlayerArgument("player")
                                .withPermission("mlp.admin.command.walkspeed")
                                .executes((sender, args) -> {
                                    final int speed = args.getByClass(0, Integer.class);
                                    final float walkSpeed = getRealWalkSpeed(speed);
                                    final CommandSender cmdTarget = args.getOrDefaultUnchecked(1, sender);
                                    if (!(cmdTarget instanceof Player target)) {
                                        sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_COMMAND_ONLY.get()));
                                        return;
                                    }
                                    target.setWalkSpeed(walkSpeed);

                                    target.sendMessage(ColorUtils.color(
                                            MLPMessages.PLAYER_WALKSPEED_SET_RECIPIENT.get(),
                                            Placeholder.parsed("speed", String.valueOf(speed)),
                                            Placeholder.parsed("player", sender.getName())
                                    ));
                                    sounds.get("player-walkspeed-set-recipient").play(target);

                                    sender.sendMessage(ColorUtils.color(
                                            MLPMessages.PLAYER_WALKSPEED_SET_SENDER.get(),
                                            Placeholder.parsed("speed", String.valueOf(speed)),
                                            Placeholder.parsed("player", target.getName())
                                    ));
                                    if (sender instanceof Player player)
                                        sounds.get("player-walkspeed-set-sender").play(player);
                                })
                );
    }

    private float getRealWalkSpeed(float userSpeed) {
        final float defaultSpeed = 0.2f;
        final float maxSpeed = 1.0f;
        if (userSpeed < 1f) {
            return defaultSpeed * userSpeed;
        } else {
            float ratio = ((userSpeed - 1f) / 9f) * (maxSpeed - defaultSpeed);
            return ratio + defaultSpeed;
        }
    }
}
