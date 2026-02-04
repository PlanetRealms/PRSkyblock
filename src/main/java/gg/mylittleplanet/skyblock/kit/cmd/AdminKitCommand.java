package gg.mylittleplanet.skyblock.kit.cmd;

import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.kit.cmd.arg.KitArgument;
import gg.mylittleplanet.skyblock.kit.config.KitConfig;
import gg.mylittleplanet.skyblock.kit.gui.AdminKitContentsGUI;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.entity.Player;

@MLPCommand
public class AdminKitCommand extends PaperUsageCommandTree {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    public AdminKitCommand() {
        super("adminkit");

        this.withPermission("mlp.admin.command.adminkit")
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
                        new PlayerArgument("player")
                                .executes((sender, args) -> {
                                    final Player target = args.getUnchecked(0);
                                    final var mlpPlayer = playerManager.getFromCache(target.getUniqueId());
                                    mlpPlayer.getLastKitUsage().clear();

                                    sender.sendMessage("Cleared all kit cooldowns for " + target.getName());
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("resetcooldown"),
                        // won't work cross server and for offline players
                        // would need to be implemented and so far I thought it wasn't worth it
                        new PlayerArgument("player"),
                        new KitArgument()
                                .executes((sender, args) -> {
                                    final Player target = args.getUnchecked(0);
                                    final String kitId = args.getRaw(1);
                                    final var mlpPlayer = playerManager.getFromCache(target.getUniqueId());
                                    mlpPlayer.getLastKitUsage().remove(kitId);

                                    sender.sendMessage("Cleared kit cooldown for kit " + kitId + " for " + target.getName());
                                })
                );
    }
}
