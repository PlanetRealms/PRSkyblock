package gg.mylittleplanet.skyblock.player.pet.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.IntegerArgument;
import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.player.pet.config.PetConfig;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import org.bukkit.entity.Player;

@MLPCommand
public class AdminPetCommand extends CommandAPICommand {

    public AdminPetCommand() {
        super("adminpet");

        this.withPermission("mlp.admin.command.pet")
                .withSubcommand(new CommandAPICommand("egg")
                        .withSubcommand(new CommandAPICommand("give")
                                .withArguments(
                                        new PlayerArgument("player"),
                                        new IntegerArgument("amount").setOptional(true)
                                )
                                .executes((sender, args) -> {
                                    final Player player = args.getUnchecked(0);
                                    final int amount = args.getOptionalByClass(1, int.class).orElse(1);

                                    if (!player.getInventory().addItem(PetConfig.Egg.ITEM.getItemStack(amount)).isEmpty()) {
                                        // FIXME what to do if inv is full? should it maybe drop?
                                        sender.sendMessage(ColorUtils.color("<red>" + player.getName() + "'s inventory is full."));
                                        return;
                                    }

                                    sender.sendMessage(ColorUtils.color("<green>Gave 1 Pet Egg to " + player.getName() + "."));
                                })
                        )
                );
    }
}
