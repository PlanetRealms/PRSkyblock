package gg.mylittleplanet.skyblock.test;

import gg.mylittleplanet.commandapi.arguments.IntegerArgument;
import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import org.bukkit.entity.Player;

import java.util.List;

@MLPCommand
public class HelpCmd extends UsageCommandTree {

    public HelpCmd() {
        super(
                "helptest",
                List.of(
                        "/helptest test1 <amount> <player>",
                        "/helptest test2 player"
                )
        );

        this.thenNestedWithHelp(
                        new LiteralArgument("test1"),
                        new IntegerArgument("amount"),
                        new IntegerArgument("count"),
                        new PlayerArgument("player")
                                .executesPlayer((sender, args) -> {
                                    final int amount = args.getUnchecked(0);
                                    final int count = args.getUnchecked(1);
                                    final Player player = args.getUnchecked(2);

                                    sender.sendMessage("test " + amount + " " + count + " " + player.getName());
                                })
                )
                .thenNestedWithHelp(
                        new LiteralArgument("test2"),
                        new LiteralArgument("player")
                                .executesPlayer((sender, args) -> {
                                    sender.sendMessage("test literal player");
                                })
                );
    }
}
