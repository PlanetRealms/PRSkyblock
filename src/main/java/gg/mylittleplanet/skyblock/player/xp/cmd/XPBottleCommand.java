package gg.mylittleplanet.skyblock.player.xp.cmd;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.config.PlayerConfig;
import gg.mylittleplanet.skyblock.player.xp.pdc.XPBottlePDC;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import gg.mylittleplanet.toolkit.utils.ExperienceUtils;
import gg.mylittleplanet.toolkit.utils.InvUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class XPBottleCommand extends PaperUsageCommandTree {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    public XPBottleCommand() {
        super("xpbottle");
        this.withPermission("mlp.command.xpbottle")
                .executesPlayer(this::onXPBottle);
    }

    private void onXPBottle(Player player, CommandArguments args) {
        final int xp = ExperienceUtils.getExp(player);
        if (xp <= 0) {
            player.sendMessage(ColorUtils.color(MLPMessages.XP_BOTTLE_NOT_ENOUGH_XP.get()));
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
            player.sendMessage(ColorUtils.color(MLPMessages.XP_BOTTLE_INVENTORY_FULL.get()));
            return;
        }

        player.getInventory().addItem(itemStack);
        player.sendMessage(ColorUtils.color(
                MLPMessages.XP_BOTTLE_RECEIVED.get(),
                Placeholder.parsed("xp", xp + "")
        ));

        player.setLevel(0);
        player.setExp(0.0f);
    }
}
