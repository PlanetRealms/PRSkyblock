package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.IntegerArgument;
import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;

@MLPCommand
public class WalkSpeedCommand extends CommandAPICommand {

    public WalkSpeedCommand() {
        super("walkspeed");

        this.withPermission("mlp.command.walkspeed")
                .withArguments(
                        new IntegerArgument("speed", 1, 10),
                        new PlayerArgument("player")
                                .withPermission("mlp.admin.command.walkspeed")
                                .executesPlayer((sender, args) -> {
                                    final int speed = args.getByClass(0, Integer.class);
                                    final float walkSpeed = getRealWalkSpeed(speed);
                                    final var target = args.getByClass(1, org.bukkit.entity.Player.class);
                                    target.setWalkSpeed(walkSpeed);
                                    // FIXME add sound and make configurable
                                    target.sendMessage("Your walk speed has been set to " + speed + " (" + walkSpeed + ") by " + sender.getName() + ".");
                                    sender.sendMessage("You have set " + target.getName() + "'s walk speed to " + speed + " (" + walkSpeed + ").");
                                })
                )
                .executesPlayer((sender, args) -> {
                    final int speed = args.getByClass(0, Integer.class);
                    final float walkSpeed = getRealWalkSpeed(speed);
                    sender.setWalkSpeed(walkSpeed);
                    // FIXME add sound and make configurable
                    sender.sendMessage("Walk speed set to " + speed + " (" + walkSpeed + ")");
                });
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
