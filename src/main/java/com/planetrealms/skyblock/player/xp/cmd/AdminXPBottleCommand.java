package com.planetrealms.skyblock.player.xp.cmd;

import com.planetrealms.commandapi.arguments.EntitySelectorArgument;
import com.planetrealms.commandapi.arguments.IntegerArgument;
import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.config.PlayerConfig;
import com.planetrealms.skyblock.player.lost_items.PlayerItemDelivery;
import com.planetrealms.skyblock.player.xp.pdc.XPBottlePDC;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.ArrayList;
import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
@NotNullByDefault
public class AdminXPBottleCommand extends PaperUsageCommandTree {

    public AdminXPBottleCommand() {
        super("adminxpbottle");

        this.withPermission("pr.admin.command.adminxpbottle")
                .thenNestedWithUsage(
                        new LiteralArgument("give"),
                        new EntitySelectorArgument.OnePlayer("player"),
                        new IntegerArgument("xp", 1),
                        new IntegerArgument("amount", 1, 4096)
                                .setOptional(true)
                                .executes(this::give)
                );
    }

    private void give(CommandSender sender, CommandArguments args) {
        final Player target = args.getUnchecked(0);
        final int xp = args.getUnchecked(1);
        final int amount = args.getOptionalByClass(2, int.class).orElse(1);
        assert target != null;

        final PRPlayer recipient = INSTANCE.getPlayerManager().getFromCache(target.getUniqueId());
        if (recipient == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_DATA,
                    target,
                    "Player data unavailable while granting XP bottles"
            );
            return;
        }

        final ItemStack bottle = PlayerConfig.XP_BOTTLE_ITEM.get()
                .clone()
                .setTagResolvers(Placeholder.parsed("xp", String.valueOf(xp)))
                .builder()
                .pdcKey(XPBottlePDC.INSTANCE, xp)
                .build();

        final int maxStackSize = bottle.getMaxStackSize();
        final List<ItemStack> bottles = new ArrayList<>();
        for (int remaining = amount; remaining > 0; remaining -= Math.min(remaining, maxStackSize)) {
            final ItemStack stack = bottle.clone();
            stack.setAmount(Math.min(remaining, maxStackSize));
            bottles.add(stack);
        }

        PlayerItemDelivery.deliver(recipient, bottles);
        sender.sendMessage(ColorUtils.color(
                "<green>Gave " + amount + " XP bottle(s) with " + xp
                        + " XP each to " + target.getName() + "."
        ));
    }
}
