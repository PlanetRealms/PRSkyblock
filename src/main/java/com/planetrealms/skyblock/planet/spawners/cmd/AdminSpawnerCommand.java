package com.planetrealms.skyblock.planet.spawners.cmd;

import com.planetrealms.commandapi.arguments.EntitySelectorArgument;
import com.planetrealms.commandapi.arguments.IntegerArgument;
import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.planet.spawners.cmd.arg.PlanetSpawnerTypeArgument;
import com.planetrealms.skyblock.planet.spawners.type.PlanetSpawnerType;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.utils.InvUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@PRCommand
public class AdminSpawnerCommand extends PaperUsageCommandTree {

    public AdminSpawnerCommand() {
        super("adminspawner");
        this.withPermission("pr.admin.command.adminspawner")
                .thenNestedWithUsage(
                        new LiteralArgument("give"),
                        new PlanetSpawnerTypeArgument(),
                        new EntitySelectorArgument.OnePlayer("target").setOptional(true),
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
