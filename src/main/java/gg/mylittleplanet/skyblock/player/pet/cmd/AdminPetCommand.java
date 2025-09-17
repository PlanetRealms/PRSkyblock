package gg.mylittleplanet.skyblock.player.pet.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.IntegerArgument;
import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.player.pet.cmd.arg.PetImplArgument;
import gg.mylittleplanet.skyblock.player.pet.cmd.arg.PetImplTypeArgument;
import gg.mylittleplanet.skyblock.player.pet.cmd.arg.PetSkinArgument;
import gg.mylittleplanet.skyblock.player.pet.config.PetConfig;
import gg.mylittleplanet.skyblock.player.pet.config.PetImplTypeConfig;
import gg.mylittleplanet.skyblock.player.pet.skin.PetSkin;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import gg.mylittleplanet.toolkit.utils.InvUtils;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@MLPCommand
public class AdminPetCommand extends CommandAPICommand {

    public AdminPetCommand() {
        super("adminpet");

        this.withPermission("mlp.admin.command.adminpet")
                .withSubcommand(new CommandAPICommand("give")
                        .withArguments(
                                new PetImplArgument(),
                                new PetImplTypeArgument(),
                                new PlayerArgument("player"),
                                new IntegerArgument("amount", 1, 64).setOptional(true)
                        )
                        .executes((sender, args) -> {
                            final PetImplTypeConfig typeConfig = args.getUnchecked(1);
                            final Player player = args.getUnchecked(2);
                            final int amount = args.getOptionalByClass(3, int.class).orElse(1);

                            final ItemStack itemStack = typeConfig.getItemStack();
                            itemStack.setAmount(amount);

                            if (!InvUtils.canFit(player.getInventory(), itemStack)) {
                                sender.sendMessage(ColorUtils.color("<red>" + player.getName() + "'s inventory is full."));
                                return;
                            }

                            player.getInventory().addItem(itemStack);
                            sender.sendMessage(ColorUtils.color("<green>Gave " + amount + " " + typeConfig.getDisplayName() + " to " + player.getName() + "."));
                        })
                )
                .withSubcommand(new CommandAPICommand("egg")
                        .withSubcommand(new CommandAPICommand("give")
                                .withArguments(
                                        new PlayerArgument("player"),
                                        new IntegerArgument("amount", 1, 64).setOptional(true)
                                )
                                .executes((sender, args) -> {
                                    final Player player = args.getUnchecked(0);
                                    final int amount = args.getOptionalByClass(1, int.class).orElse(1);
                                    final ItemStack itemStack = PetConfig.Egg.ITEM.get().getItemStack(amount);

                                    if (!InvUtils.canFit(player.getInventory(), itemStack)) {
                                        sender.sendMessage(ColorUtils.color("<red>" + player.getName() + "'s inventory is full."));
                                        return;
                                    }

                                    player.getInventory().addItem(itemStack);
                                    sender.sendMessage(ColorUtils.color("<green>Gave 1 Pet Egg to " + player.getName() + "."));
                                })
                        )
                )
                .withSubcommand(new CommandAPICommand("skin")
                        .withSubcommand(new CommandAPICommand("give")
                                .withArguments(
                                        new PetSkinArgument(),
                                        new PlayerArgument("player"),
                                        new IntegerArgument("amount", 1, 64).setOptional(true)
                                )
                                .executes((sender, args) -> {
                                    final PetSkin petSkin = args.getUnchecked(0);
                                    final Player player = args.getUnchecked(1);
                                    final int amount = args.getOptionalByClass(2, int.class).orElse(1);

                                    final ItemStack itemStack = petSkin.getItemStack(amount);
                                    if (!InvUtils.canFit(player.getInventory(), itemStack)) {
                                        sender.sendMessage(ColorUtils.color("<red>" + player.getName() + "'s inventory is full."));
                                        return;
                                    }
                                    player.getInventory().addItem(itemStack);
                                    sender.sendMessage(ColorUtils.color("<green>Gave " + amount + " " + petSkin.getDisplayName() + " to " + player.getName() + "."));
                                })
                        )
                );
    }
}
