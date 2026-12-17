package com.planetrealms.skyblock.player.vault.cmd;

import com.planetrealms.commandapi.arguments.IntegerArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.vault.PlayerVault;
import com.planetrealms.skyblock.player.vault.gui.PlayerVaultGUI;
import com.planetrealms.skyblock.player.vault.gui.PlayerVaultListGUI;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.utils.PermissionUtils;

import java.util.Optional;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class PvCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PRSounds sounds = INSTANCE.getSounds();

    public PvCommand() {
        super("pv");

        this.then(new IntegerArgument("number", 1)
                .setOptional(true)
                .executesPlayer((sender, args) -> {
                    final Optional<Integer> number = args.getOptionalUnchecked(0);

                    final PRPlayer player = playerManager.getFromCache(sender.getUniqueId());
                    final int unlockedVaults = PermissionUtils.getMaxAmount(sender, "pr.player.vaults", 0);

                    if (number.isEmpty()) {
                        new PlayerVaultListGUI(player).show(sender);
                        return;
                    }

                    final int vaultNumber = number.get();

                    if (vaultNumber > unlockedVaults) {
                        sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_VAULT_LOCKED.get()));
                        sounds.get("player-vault-locked").play(sender);
                        return;
                    }

                    final PlayerVault vault = player.getVaults()
                            .computeIfAbsent(vaultNumber, k -> new PlayerVault());

                    new PlayerVaultGUI(vault, vaultNumber, player);
                })
        );
    }
}
