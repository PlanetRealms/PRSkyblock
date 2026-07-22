package com.planetrealms.skyblock.kit.cmd;

import com.planetrealms.commandapi.arguments.EntitySelectorArgument;
import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.kit.cmd.arg.KitArgument;
import com.planetrealms.skyblock.kit.config.KitConfig;
import com.planetrealms.skyblock.kit.gui.AdminKitContentsGUI;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.entity.Player;

@PRCommand
public class AdminKitCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = PRSkyblock.INSTANCE.getPlayerManager();

    public AdminKitCommand() {
        super("adminkit");

        this.withPermission("pr.admin.command.adminkit")
                .thenNestedWithUsage(
                        new LiteralArgument("contents"),
                        new KitArgument()
                                .executesPlayer((sender, args) -> {
                                    final KitConfig kitConfig = args.getUnchecked(0);
                                    final String kitId = args.getRaw(0);
                                    new AdminKitContentsGUI(sender, kitId, kitConfig);
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("resetcooldownall"),
                        // won't work cross server and for offline players
                        // would need to be implemented and so far I thought it wasn't worth it
                        new EntitySelectorArgument.OnePlayer("player")
                                .executes((sender, args) -> {
                                    final Player target = args.getUnchecked(0);
                                    final var PRPlayer = playerManager.getFromCache(target.getUniqueId());
                                    PRPlayer.getLastKitUsage().clear();

                                    sender.sendMessage("Cleared all kit cooldowns for " + target.getName());
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("resetcooldown"),
                        // won't work cross server and for offline players
                        // would need to be implemented and so far I thought it wasn't worth it
                        new EntitySelectorArgument.OnePlayer("player"),
                        new KitArgument()
                                .executes((sender, args) -> {
                                    final Player target = args.getUnchecked(0);
                                    final String kitId = args.getRaw(1);
                                    final var PRPlayer = playerManager.getFromCache(target.getUniqueId());
                                    PRPlayer.getLastKitUsage().remove(kitId);

                                    sender.sendMessage("Cleared kit cooldown for kit " + kitId + " for " + target.getName());
                                })
                );
    }
}
