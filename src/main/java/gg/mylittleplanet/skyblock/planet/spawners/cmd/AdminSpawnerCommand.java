package gg.mylittleplanet.skyblock.planet.spawners.cmd;

import gg.mylittleplanet.commandapi.arguments.IntegerArgument;
import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.planet.spawners.cmd.arg.PlanetSpawnerTypeArgument;
import gg.mylittleplanet.skyblock.planet.spawners.type.PlanetSpawnerType;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import gg.mylittleplanet.toolkit.utils.InvUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@MLPCommand
public class AdminSpawnerCommand extends PaperUsageCommandTree {

    public AdminSpawnerCommand() {
        super("adminspawner");
        this.withPermission("mlp.admin.command.adminspawner")
                .thenNestedWithUsage(
                        new LiteralArgument("give"),
                        new PlanetSpawnerTypeArgument(),
                        new PlayerArgument("target").setOptional(true),
                        new IntegerArgument("amount", 1, 64).setOptional(true)
                                .executes(this::onGive)
                );
    }

    private void onGive(CommandSender sender, CommandArguments args) {
        final PlanetSpawnerType type = args.getUnchecked(0);
        assert type != null;

        final CommandSender targetSender = (CommandSender) args.getOptionalUnchecked(1).orElse(sender);
        if (!(targetSender instanceof Player player)) {
            sender.sendMessage(ColorUtils.color("<red>Only players can receive spawners!"));
            return;
        }
        final int amount = (int) args.getOptionalUnchecked(2).orElse(1);

        final ItemStack item = type.toItemStack();
        item.setAmount(amount);

        if (!InvUtils.canFit(player.getInventory(), item)) {
            sender.sendMessage(ColorUtils.color("<red>The target's inventory is full!"));
            return;
        }

        player.getInventory().addItem(item);
        player.sendMessage(ColorUtils.color(
                "<green>Received spawner type: <amount>x <type>",
                Placeholder.parsed("amount", amount + ""),
                Placeholder.parsed("type", type.entityType().name())
        ));
    }
}
