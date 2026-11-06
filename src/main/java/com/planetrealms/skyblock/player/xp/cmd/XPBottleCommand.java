package com.planetrealms.skyblock.player.xp.cmd;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.config.PlayerConfig;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.lost_items.PlayerItemDelivery;
import com.planetrealms.skyblock.player.xp.pdc.XPBottlePDC;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.utils.ExperienceUtils;
import com.planetrealms.toolkit.utils.InvUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

@PRCommand
public class XPBottleCommand extends PaperUsageCommandTree {

    public XPBottleCommand() {
        super("xpbottle");
        this.withPermission("pr.command.xpbottle")
                .executesPlayer(this::onXPBottle);
    }

    private void onXPBottle(Player player, CommandArguments args) {
        final int xp = ExperienceUtils.getExp(player);
        if (xp <= 0) {
            player.sendMessage(ColorUtils.color(PRMessages.XP_BOTTLE_NOT_ENOUGH_XP.get()));
            return;
        }

        final ItemStack itemStack = PlayerConfig.XP_BOTTLE_ITEM.get()
                .clone()
                .setTagResolvers(
                        Placeholder.parsed("xp", xp + "")
                )
                .builder()
                .pdcKey(XPBottlePDC.INSTANCE, xp)
                .build();

        if (!InvUtils.canFit(player.getInventory(), itemStack)) {
            player.sendMessage(ColorUtils.color(PRMessages.XP_BOTTLE_INVENTORY_FULL.get()));
            return;
        }

        final PRPlayer recipient = INSTANCE.getPlayerManager().get(player);
        if (recipient == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_DATA,
                    player,
                    "Player data unavailable while creating XP bottle"
            );
            return;
        }

        PlayerItemDelivery.deliver(recipient, List.of(itemStack));
        player.sendMessage(ColorUtils.color(
                PRMessages.XP_BOTTLE_RECEIVED.get(),
                Placeholder.parsed("xp", xp + "")
        ));

        player.setLevel(0);
        player.setExp(0.0f);
    }
}
