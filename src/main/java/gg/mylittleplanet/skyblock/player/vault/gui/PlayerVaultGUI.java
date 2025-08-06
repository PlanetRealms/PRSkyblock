package gg.mylittleplanet.skyblock.player.vault.gui;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.player.vault.PlayerVault;
import gg.mylittleplanet.toolkit.gui.impl.StorageGUI;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerVaultGUI extends StorageGUI implements Listener {
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();

    private final PlayerVault playerVault;
    private final int vaultNum;

    public PlayerVaultGUI(@NotNull PlayerVault playerVault, int vaultNum, @NotNull HumanEntity entity) {
        super(
                INSTANCE,
                INSTANCE.getTaskScheduler(),
                new PlayerVaultGUIHolder(),
                54,
                Component.text("Vault"), // FIXME make configurable
                entity
        );

        this.playerVault = playerVault;
        this.vaultNum = vaultNum;

        sounds.get("player-vault-open").play(entity);
        this.initialize();
    }

    private void initialize() {
        final ItemStack[] vaultContents = Arrays.copyOf(
                playerVault.getVaultsContents().computeIfAbsent(vaultNum, k -> new ItemStack[54]),
                54
        );
        super.getInv().setContents(vaultContents);
    }

    private void saveNewItems(ItemStack[] newVaultItems) {
        ItemStack[] modItems = Arrays.stream(newVaultItems)
                .map(item -> {
                    if (item == null) return null;
                    if (item.getType() == Material.AIR) return null;
                    return item;
                })
                .toArray(ItemStack[]::new);
        playerVault.getVaultsContents().put(vaultNum, modItems);
    }

    @Override
    public void onContentChange(@Nullable ItemStack @NotNull [] itemStacks) {
        this.saveNewItems(itemStacks);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    @Override
    public void onInvClose(InventoryCloseEvent event) {
        final Player player = (Player) event.getPlayer();
        sounds.get("player-vault-close").play(player);
        super.onInvClose(event);
    }
}