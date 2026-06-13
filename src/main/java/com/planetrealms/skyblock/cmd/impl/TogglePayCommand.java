package com.planetrealms.skyblock.cmd.impl;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.entity.Player;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class TogglePayCommand extends PaperUsageCommandTree {

    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    public TogglePayCommand() {
        super("togglepay");
        this.executesPlayer(this::onTogglePay);
    }

    private void onTogglePay(Player player, CommandArguments args) {
        final PRPlayer PRPlayer = this.playerManager.getFromCache(player.getUniqueId());
        PRPlayer.setPaymentsEnabled(!PRPlayer.isPaymentsEnabled());

        player.sendMessage(ColorUtils.color(
                    PRPlayer.isPaymentsEnabled() ?
                        PRMessages.PAYMENTS_ENABLED.get() :
                        PRMessages.PAYMENTS_DISABLED.get())
        );
    }
}
