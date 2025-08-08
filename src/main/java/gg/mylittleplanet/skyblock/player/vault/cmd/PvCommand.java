package gg.mylittleplanet.skyblock.player.vault.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.IntegerArgument;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.vault.PlayerVaults;
import gg.mylittleplanet.skyblock.player.vault.gui.PlayerVaultGUI;

import java.util.Optional;

@MLPCommand
public class PvCommand extends CommandAPICommand {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    public PvCommand() {
        super("pv");

        this.withOptionalArguments(new IntegerArgument("number", 1, 10)) // FIXME add custom argument with
                .executesPlayer((sender, args) -> {
                    final Optional<Integer> number = args.getOptionalUnchecked(0);

                    if (number.isEmpty()) {
                        // FIXME open list of vaults GUI
                        return;
                    }

                    final int vaultNumber = number.get();

                    final MLPPlayer player = playerManager.get(sender.getUniqueId());
                    final PlayerVaults vault = player.getVaults();

                    new PlayerVaultGUI(vault, vaultNumber, sender);
                });
    }
}
