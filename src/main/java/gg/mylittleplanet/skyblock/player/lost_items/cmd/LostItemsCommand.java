package gg.mylittleplanet.skyblock.player.lost_items.cmd;

import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.skyblock.player.lost_items.PlayerLostItemsGUI;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class LostItemsCommand extends PaperUsageCommandTree {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();

    public LostItemsCommand() {
        super("lostitems");

        this.executesPlayer((player, args) -> {
            if (!cooldownManager.addAndHandleActionCooldown(player, "player-lost-items-gui-open", 1000))
                return;

            final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
            new PlayerLostItemsGUI(mlpPlayer).show(player);
        });
    }
}
