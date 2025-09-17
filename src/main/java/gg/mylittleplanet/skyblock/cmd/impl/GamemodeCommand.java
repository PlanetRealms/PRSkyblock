package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;

@MLPCommand
public class GamemodeCommand extends CommandAPICommand {

    public GamemodeCommand() {
        super("gmc");

        this.withAliases("gms", "gma", "gmsp", "creative", "survival", "adventure", "spectator", "spec")
                .withPermission("mlp.command.gamemode")
                .executesPlayer((sender, args) -> {
                    System.out.println("Full input = " + args.fullInput());
                    final String cmd = args.fullInput().split(" ")[0].toLowerCase().substring(1); // remove leading /
                    System.out.println("CMD = " + cmd);
                    switch (cmd) {
                        case "gmc", "creative" -> sender.setGameMode(org.bukkit.GameMode.CREATIVE);
                        case "gms", "survival" -> sender.setGameMode(org.bukkit.GameMode.SURVIVAL);
                        case "gma", "adventure" -> sender.setGameMode(org.bukkit.GameMode.ADVENTURE);
                        case "gmsp", "spectator", "spec" -> sender.setGameMode(org.bukkit.GameMode.SPECTATOR);
                    }

                    // FIXME play sound and make configurable
                    sender.sendMessage("Set gamemode to " + sender.getGameMode().name() + ".");
                })
                .withArguments(new PlayerArgument("player")
                        .withPermission("mlp.admin.command.gamemode")
                        .executesPlayer((sender, args) -> {
                            final var target = args.getByClass(0, org.bukkit.entity.Player.class);
                            System.out.println("Full input = " + args.fullInput());
                            final String cmd = args.fullInput().split(" ")[0].toLowerCase().substring(1); // remove leading /
                            System.out.println("CMD = " + cmd);
                            switch (cmd) {
                                case "gmc", "creative" -> target.setGameMode(org.bukkit.GameMode.CREATIVE);
                                case "gms", "survival" -> target.setGameMode(org.bukkit.GameMode.SURVIVAL);
                                case "gma", "adventure" -> target.setGameMode(org.bukkit.GameMode.ADVENTURE);
                                case "gmsp", "spectator", "spec" -> target.setGameMode(org.bukkit.GameMode.SPECTATOR);
                            }

                            // FIXME play sound and make configurable
                            target.sendMessage("Your gamemode has been set to " + target.getGameMode().name() + " by " + sender.getName() + ".");
                            sender.sendMessage("You have set " + target.getName() + "'s gamemode to " + target.getGameMode().name() + ".");
                        })
                );
    }
}
