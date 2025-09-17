package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.IntegerArgument;
import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import org.bukkit.entity.Player;

@MLPCommand
public class FlySpeedCommand extends CommandAPICommand {

    public FlySpeedCommand() {
        super("flyspeed");

        this.withPermission("mlp.command.flyspeed")
                .withArguments(
                        new IntegerArgument("speed", 1, 10),
                        new PlayerArgument("player")
                                .withPermission("mlp.admin.command.flyspeed")
                                .executesPlayer((sender, args) -> {
                                    final int speed = args.getByClass(0, Integer.class);
                                    final float flySpeed = getRealFlySpeed(speed);
                                    final var target = args.getByClass(1, Player.class);
                                    target.setFlySpeed(flySpeed);
                                    // FIXME add sound and make configurable
                                    target.sendMessage("Your fly speed has been set to " + speed + " (" + flySpeed + ") by " + sender.getName() + ".");
                                    sender.sendMessage("You have set " + target.getName() + "'s fly speed to " + speed + " (" + flySpeed + ").");
                                })
                )
                .executesPlayer((sender, args) -> {
                    final int speed = args.getByClass(0, Integer.class);
                    final float flySpeed = getRealFlySpeed(speed);
                    sender.setFlySpeed(flySpeed);
                    // FIXME add sound and make configurable
                    sender.sendMessage("Fly speed set to " + speed + " (" + flySpeed + ")");
                });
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
