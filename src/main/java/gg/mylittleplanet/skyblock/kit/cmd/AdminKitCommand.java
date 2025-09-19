package gg.mylittleplanet.skyblock.kit.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.kit.cmd.arg.KitArgument;
import gg.mylittleplanet.skyblock.kit.config.KitConfig;
import gg.mylittleplanet.skyblock.kit.gui.AdminKitContentsGUI;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.bukkit.entity.Player;

// FIXME finish this
@MLPCommand
public class AdminKitCommand extends CommandAPICommand {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    public AdminKitCommand() {
        super("adminkit");

        this.withSubcommand(new CommandAPICommand("contents")
                        .withArguments(new KitArgument())
                        .executesPlayer((sender, args) -> {
                            final KitConfig kitConfig = args.getUnchecked(0);
                            final String kitId = args.getRaw(0);
                            new AdminKitContentsGUI(sender, kitId, kitConfig);
                        })
                )
                .withSubcommand(new CommandAPICommand("resetcooldownall")
                        // won't work cross server and for offline players
                        // would need to be implemented and so far I thought it wasn't worth it
                        .withArguments(new PlayerArgument("player"))
                        .executesPlayer((sender, args) -> {
                            final Player target = args.getUnchecked(0);
                            final var mlpPlayer = playerManager.getFromCache(target.getUniqueId());
                            mlpPlayer.getLastKitUsage().clear();

                            System.out.println("KITS = " + MLPSkyblock.INSTANCE.getKitConfigManager().getMap());
                            sender.sendMessage("Cleared all kit cooldowns for " + target.getName());
                        })
                )
                .withSubcommand(new CommandAPICommand("resetcooldown")
                        // won't work cross server and for offline players
                        // would need to be implemented and so far I thought it wasn't worth it
                        .withArguments(new PlayerArgument("player"))
                        .withArguments(new KitArgument())
                        .executesPlayer((sender, args) -> {
                            final Player target = args.getUnchecked(0);
                            final String kitId = args.getRaw(1);
                            final var mlpPlayer = playerManager.getFromCache(target.getUniqueId());
                            mlpPlayer.getLastKitUsage().remove(kitId);

                            sender.sendMessage("Cleared kit cooldown for kit " + kitId + " for " + target.getName());
                        })
                );
    }
}
