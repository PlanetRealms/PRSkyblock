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
public class GamemodeCommand extends PaperUsageCommandTree {
    private final PRSounds sounds = PRSkyblock.INSTANCE.getSounds();

    public GamemodeCommand() {
        super("gmc");

        this.withAliases("gms", "gma", "gmsp", "creative", "survival", "adventure", "spectator", "spec")
                .withPermission("pr.admin.command.gamemode")
                .executesPlayer((sender, args) -> {
                    final String cmd = args.fullInput().split(" ")[0].toLowerCase().substring(1); // remove leading /
                    switch (cmd) {
                        case "gmc", "creative" -> sender.setGameMode(org.bukkit.GameMode.CREATIVE);
                        case "gms", "survival" -> sender.setGameMode(org.bukkit.GameMode.SURVIVAL);
                        case "gma", "adventure" -> sender.setGameMode(org.bukkit.GameMode.ADVENTURE);
                        case "gmsp", "spectator", "spec" -> sender.setGameMode(org.bukkit.GameMode.SPECTATOR);
                    }

                    sender.sendMessage(ColorUtils.color(
                            PRMessages.PLAYER_GAMEMODE_SET.get(),
                            Placeholder.parsed("gamemode", sender.getGameMode().name())
                    ));
                    sounds.get("player-gamemode-set").play(sender);
                })
                .then(new EntitySelectorArgument.OnePlayer("player")
                        .executes((sender, args) -> {
                            final CommandSender cmdTarget = args.getOrDefaultUnchecked(0, sender);
                            if (!(cmdTarget instanceof Player target)) {
                                sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_COMMAND_ONLY.get()));
                                return;
                            }
                            final String cmd = args.fullInput().split(" ")[0].toLowerCase().substring(1); // remove leading /
                            switch (cmd) {
                                case "gmc", "creative" -> target.setGameMode(org.bukkit.GameMode.CREATIVE);
                                case "gms", "survival" -> target.setGameMode(org.bukkit.GameMode.SURVIVAL);
                                case "gma", "adventure" -> target.setGameMode(org.bukkit.GameMode.ADVENTURE);
                                case "gmsp", "spectator", "spec" -> target.setGameMode(org.bukkit.GameMode.SPECTATOR);
                            }

                            target.sendMessage(ColorUtils.color(
                                    PRMessages.PLAYER_GAMEMODE_SET_RECIPIENT.get(),
                                    Placeholder.parsed("player", sender.getName()),
                                    Placeholder.parsed("gamemode", target.getGameMode().name())
                            ));
                            sounds.get("player-gamemode-set-recipient").play(target);

                            sender.sendMessage(ColorUtils.color(
                                    PRMessages.PLAYER_GAMEMODE_SET_SENDER.get(),
                                    Placeholder.parsed("player", target.getName()),
                                    Placeholder.parsed("gamemode", target.getGameMode().name())
                            ));
                            if (sender instanceof Player player)
                                sounds.get("player-gamemode-set-sender").play(player);
                        })
                );
    }
}
