package gg.mylittleplanet.skyblock.menu.cmd;

import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.menu.cmd.arg.MenuConfigArgument;
import gg.mylittleplanet.skyblock.menu.config.MenuConfig;
import gg.mylittleplanet.skyblock.menu.gui.MenuGUI;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.entity.Player;

@MLPCommand
public class AdminMenuCommand extends PaperUsageCommandTree {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    public AdminMenuCommand() {
        super("adminmenu");

        this.withPermission("mlp.admin.command.adminmenu")
                .thenNestedWithUsage(
                        new MenuConfigArgument(),
                        new PlayerArgument("player")
                                .executes((sender, args) -> {
                                    final MenuConfig menuConfig = args.getUnchecked(0);
                                    final Player player = args.getUnchecked(1);

                                    final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());

                                    new MenuGUI(mlpPlayer, menuConfig).show(player);
                                }));
    }
}
