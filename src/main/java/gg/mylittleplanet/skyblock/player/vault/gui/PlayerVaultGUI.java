package gg.mylittleplanet.skyblock.player.vault.gui;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.player.vault.PlayerVaults;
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

import java.util.ArrayList;
import java.util.Arrays;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerVaultGUI extends StorageGUI implements Listener {
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();

    private final PlayerVaults playerVaults;
    private final int vaultNum;

    public PlayerVaultGUI(@NotNull PlayerVaults playerVaults, int vaultNum, @NotNull HumanEntity entity) {
        super(
                INSTANCE,
                INSTANCE.getTaskScheduler(),
                new PlayerVaultGUIHolder(),
                54,
                Component.text("Vault"), // FIXME make configurable
                entity
        );

        this.playerVaults = playerVaults;
        this.vaultNum = vaultNum;

        sounds.get("player-vault-open").play(entity);
        this.initialize();
    }

    private void initialize() {
        System.out.println("VAULT CONTENTS = " + playerVaults.getVaultsContents());
        System.out.println("VAULT NUM = " + vaultNum);
        System.out.println("VAULT CONTENTS FOR VAULT " + vaultNum + " = " + playerVaults.getVaultsContents().get(vaultNum));

        final ItemStack[] vaultContents = playerVaults.getVaultsContents()
                .computeIfAbsent(vaultNum, k -> new ArrayList<>(54))
                .toArray(new ItemStack[54]);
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
        playerVaults.getVaultsContents().put(vaultNum, new ArrayList<>(Arrays.asList(modItems)));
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