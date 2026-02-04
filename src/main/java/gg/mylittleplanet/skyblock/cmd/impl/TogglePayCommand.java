package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.entity.Player;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class TogglePayCommand extends PaperUsageCommandTree {

    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    public TogglePayCommand() {
        super("togglepay");
        this.executesPlayer(this::onTogglePay);
    }

    private void onTogglePay(Player player, CommandArguments args) {
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        mlpPlayer.setPaymentsEnabled(!mlpPlayer.isPaymentsEnabled());

        player.sendMessage(ColorUtils.color(
                    mlpPlayer.isPaymentsEnabled() ?
                        MLPMessages.PAYMENTS_ENABLED.get() :
                        MLPMessages.PAYMENTS_DISABLED.get())
        );
    }
}
