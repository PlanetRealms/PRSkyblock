package com.planetrealms.skyblock.menu.cmd;

import com.planetrealms.commandapi.arguments.EntitySelectorArgument;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.menu.cmd.arg.MenuConfigArgument;
import com.planetrealms.skyblock.menu.config.MenuConfig;
import com.planetrealms.skyblock.menu.gui.MenuGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.entity.Player;

@PRCommand
public class AdminMenuCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = PRSkyblock.INSTANCE.getPlayerManager();

    public AdminMenuCommand() {
        super("adminmenu");

        this.withPermission("pr.admin.command.adminmenu")
                .thenNestedWithUsage(
                        new MenuConfigArgument(),
                        new EntitySelectorArgument.OnePlayer("player")
                                .executes((sender, args) -> {
                                    final MenuConfig menuConfig = args.getUnchecked(0);
                                    final Player player = args.getUnchecked(1);

                                    final PRPlayer PRPlayer = this.playerManager.getFromCache(player.getUniqueId());

                                    new MenuGUI(PRPlayer, menuConfig).show(player);
                                }));
    }
}
