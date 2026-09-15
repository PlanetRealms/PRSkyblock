package com.planetrealms.skyblock.player.lost_items.cmd;

import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.skyblock.player.lost_items.PlayerLostItemsGUI;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class LostItemsCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();

    public LostItemsCommand() {
        super("lostitems");

        this.executesPlayer((player, args) -> {
            if (!cooldownManager.addAndHandleActionCooldown(player, "player-lost-items-gui-open", 1000))
                return;

            final PRPlayer prPlayer = playerManager.getFromCache(player.getUniqueId());
            new PlayerLostItemsGUI(prPlayer).show(player);
        });
    }
}
