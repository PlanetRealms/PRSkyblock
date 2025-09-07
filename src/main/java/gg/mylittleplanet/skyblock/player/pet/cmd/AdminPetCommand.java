package gg.mylittleplanet.skyblock.player.pet.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.IntegerArgument;
import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.pet.config.PetConfig;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import gg.mylittleplanet.toolkit.utils.InvUtils;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@MLPCommand
public class AdminPetCommand extends CommandAPICommand {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    public AdminPetCommand() {
        super("adminpet");

        this.withPermission("mlp.admin.command.pet")
                .withSubcommand(new CommandAPICommand("egg")
                        .withSubcommand(new CommandAPICommand("give")
                                .withArguments(
                                        new PlayerArgument("player"),
                                        new IntegerArgument("amount", 1, 64).setOptional(true)
                                )
                                .executes((sender, args) -> {
                                    final Player player = args.getUnchecked(0);
                                    final int amount = args.getOptionalByClass(1, int.class).orElse(1);
                                    final ItemStack itemStack = PetConfig.Egg.ITEM.getItemStack(amount);

                                    if (!InvUtils.canFit(player.getInventory(), itemStack)) {
                                        sender.sendMessage(ColorUtils.color("<red>" + player.getName() + "'s inventory is full."));
                                        return;
                                    }

                                    player.getInventory().addItem(itemStack);
                                    sender.sendMessage(ColorUtils.color("<green>Gave 1 Pet Egg to " + player.getName() + "."));
                                })
                        )
                );
    }
}
