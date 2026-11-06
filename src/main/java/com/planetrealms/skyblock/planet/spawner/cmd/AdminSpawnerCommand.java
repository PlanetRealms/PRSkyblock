package com.planetrealms.skyblock.planet.spawner.cmd;

import com.planetrealms.commandapi.arguments.EntitySelectorArgument;
import com.planetrealms.commandapi.arguments.IntegerArgument;
import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.planet.spawner.cmd.arg.PlanetSpawnerTypeArgument;
import com.planetrealms.skyblock.planet.spawner.type.PlanetSpawnerType;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.lost_items.PlayerItemDelivery;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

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

        final PRPlayer recipient = INSTANCE.getPlayerManager().get(player);
        if (recipient == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_DATA,
                    player,
                    "Player data unavailable during admin spawner delivery"
            );
            return;
        }

        PlayerItemDelivery.deliver(recipient, List.of(item));
        player.sendMessage(ColorUtils.color(
                "<green>Received spawner type: <amount>x <type>",
                Placeholder.parsed("amount", amount + ""),
                Placeholder.parsed("type", type.entityType().name())
        ));
    }
}
