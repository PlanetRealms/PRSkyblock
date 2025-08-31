package gg.mylittleplanet.skyblock.player.pet.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.IntegerArgument;
import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.pet.config.PetConfig;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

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
                                    final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
                                    final int amount = args.getOptionalByClass(1, int.class).orElse(1);

                                    final Map<Integer, ItemStack> unAdded = player.getInventory().addItem(PetConfig.Egg.ITEM.getItemStack(amount));
                                    if (!unAdded.isEmpty()) {
                                        mlpPlayer.addLostItems(unAdded.values().toArray(ItemStack[]::new));
                                        return;
                                    }

                                    sender.sendMessage(ColorUtils.color("<green>Gave 1 Pet Egg to " + player.getName() + "."));
                                })
                        )
                );
    }
}
