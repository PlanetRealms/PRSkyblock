package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

@MLPCommand
public class GamemodeCommand extends CommandAPICommand {
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();

    public GamemodeCommand() {
        super("gmc");

        this.withAliases("gms", "gma", "gmsp", "creative", "survival", "adventure", "spectator", "spec")
                .withPermission("mlp.admin.command.gamemode")
                // FIXME doesn't work!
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

                    sender.sendMessage(ColorUtils.color(
                            MLPMessages.PLAYER_GAMEMODE_SET.get(),
                            Placeholder.parsed("gamemode", sender.getGameMode().name())
                    ));
                    sounds.get("player-gamemode-set").play(sender);
                })
                .withArguments(new PlayerArgument("player")
                        .setOptional(true)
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

                            target.sendMessage(ColorUtils.color(
                                    MLPMessages.PLAYER_GAMEMODE_SET_RECIPIENT.get(),
                                    Placeholder.parsed("player", sender.getName()),
                                    Placeholder.parsed("gamemode", target.getGameMode().name())
                            ));
                            sounds.get("player-gamemode-set-recipient").play(target);

                            sender.sendMessage(ColorUtils.color(
                                    MLPMessages.PLAYER_GAMEMODE_SET_SENDER.get(),
                                    Placeholder.parsed("player", target.getName()),
                                    Placeholder.parsed("gamemode", target.getGameMode().name())
                            ));
                            sounds.get("player-gamemode-set-sender").play(sender);
                        })
                );
    }
}
