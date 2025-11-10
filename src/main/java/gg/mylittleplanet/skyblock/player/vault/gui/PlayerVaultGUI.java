package gg.mylittleplanet.skyblock.player.vault.gui;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.vault.PlayerVault;
import gg.mylittleplanet.skyblock.player.vault.config.PlayerVaultConfig;
import gg.mylittleplanet.toolkit.gui.impl.StorageGUI;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.HashMap;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerVaultGUI extends StorageGUI implements Listener {
    private final PlayerVault playerVault;
    private final MLPPlayer mlpPlayer;

    public PlayerVaultGUI(@NotNull PlayerVault playerVault, int vaultNum, @NotNull MLPPlayer mlpPlayer) {
        super(
                INSTANCE,
                INSTANCE.getTaskScheduler(),
                new PlayerVaultGUIHolder(),
                54,
                ColorUtils.color(
                        PlayerVaultConfig.GUI.TITLE.get(),
                        Placeholder.parsed("vault_num", String.valueOf(vaultNum))
                ),
                mlpPlayer.getOnlinePlayer()
        );

        this.playerVault = playerVault;
        this.mlpPlayer = mlpPlayer;

        INSTANCE.getSounds().get("player-vault-open").play(mlpPlayer.getOnlinePlayer());
        this.initialize();
    }

    private void initialize() {
        final HashMap<Integer, ItemStack> vaultsContents = playerVault.getContents();
        final ItemStack[] vaultContents = new ItemStack[54];

        for (int i = 0; i < 54; i++)
            vaultContents[i] = vaultsContents.getOrDefault(i, null);

        super.getInv().setContents(vaultContents);
    }

    private void saveNewItems(ItemStack[] newVaultItems) {
        final ItemStack[] modItems = Arrays.stream(newVaultItems)
                .map(item -> {
                    if (item == null) return null;
                    if (item.getType() == Material.AIR) return null;
                    return item;
                })
                .toArray(ItemStack[]::new);

        final HashMap<Integer, ItemStack> vaultsContents = new HashMap<>();
        for (int i = 0; i < modItems.length; i++)
            if (modItems[i] != null && !modItems[i].getType().isEmpty())
                vaultsContents.put(i, modItems[i]);

        playerVault.setContents(vaultsContents);
    }

    @Override
    public void onContentChange(@Nullable ItemStack @NotNull [] itemStacks) {
        this.saveNewItems(itemStacks);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    @Override
    public void onInvClose(InventoryCloseEvent event) {
        final Player player = (Player) event.getPlayer();
        INSTANCE.getSounds().get("player-vault-close").play(player);
        super.onInvClose(event);
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                new PlayerVaultListGUI(mlpPlayer).show(player)
        ));
    }
}