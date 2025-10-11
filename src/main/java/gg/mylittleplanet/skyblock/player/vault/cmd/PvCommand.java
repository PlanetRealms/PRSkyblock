package gg.mylittleplanet.skyblock.player.vault.cmd;

import gg.mylittleplanet.commandapi.arguments.IntegerArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.vault.PlayerVault;
import gg.mylittleplanet.skyblock.player.vault.gui.PlayerVaultGUI;
import gg.mylittleplanet.skyblock.player.vault.gui.PlayerVaultListGUI;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import gg.mylittleplanet.toolkit.utils.PermissionUtils;

import java.util.HashMap;
import java.util.Optional;

@MLPCommand
public class PvCommand extends UsageCommandTree {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    public PvCommand() {
        super("pv");

        this.then(new IntegerArgument("number", 1)
                .setOptional(true)
                .executesPlayer((sender, args) -> {
                    final Optional<Integer> number = args.getOptionalUnchecked(0);

                    final MLPPlayer player = playerManager.getFromCache(sender.getUniqueId());
                    final int unlockedVaults = PermissionUtils.getAmount(sender, "mlp.player.vaults", 0);

                    if (number.isEmpty()) {
                        new PlayerVaultListGUI(player, unlockedVaults).show(sender);
                        return;
                    }

                    final int vaultNumber = number.get();

                    if (vaultNumber > unlockedVaults) {
                        sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_VAULT_LOCKED.get()));
                        return;
                    }

                    final PlayerVault vault = player.getVaults()
                            .computeIfAbsent(vaultNumber, k -> new PlayerVault(new HashMap<>()));

                    new PlayerVaultGUI(vault, vaultNumber, sender);
                })
        );
    }
}
